package bg.sofia.uni.fmi.mjt.server;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.requester.CacheRequester;
import bg.sofia.uni.fmi.mjt.api.requester.HttpRequester;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import bg.sofia.uni.fmi.mjt.json.InstantAdapter;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import bg.sofia.uni.fmi.mjt.server.cache.storage.BarcodeStorage;
import bg.sofia.uni.fmi.mjt.server.cache.storage.FoodStorage;
import bg.sofia.uni.fmi.mjt.server.cache.storage.QueryStorage;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import bg.sofia.uni.fmi.mjt.server.repository.FoodDataRepository;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import bg.sofia.uni.fmi.mjt.server.thread.AcceptorWorker;
import bg.sofia.uni.fmi.mjt.server.thread.IOWorker;
import bg.sofia.uni.fmi.mjt.server.thread.ServerInputHandler;
import bg.sofia.uni.fmi.mjt.util.NioUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Server {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 7777;
    private static final int IO_WORKER_COUNT = 4;
    private static final int REQUEST_WORKER_COUNT = 200;
    private static final Duration CACHE_TIME_TO_LIVE = Duration.ofDays(1);
    private static final String API_KEY_NAME = "FOOD_API_KEY";
    private static final int SHUTDOWN_POOL_TIMEOUT_SECONDS = 1;
    private static final int SHUTDOWN_REQUEST_POOL_TIMEOUT_SECONDS = 5;

    private final IOWorker[] ioWorkers;
    private final ExecutorService acceptPool;
    private final ExecutorService ioPool;
    private final ExecutorService requestPool;
    private final ExecutorService commandPool;
    private final Logger logger;
    private final FoodRepository foodRepository;
    private final Gson apiGson;
    private final Gson cacheGson;
    private final Cache cache;
    private final HttpClient httpClient;
    private Selector selector;
    private ServerSocketChannel server;
    private AcceptorWorker acceptorWorker;
    private ServerInputHandler commandWorker;

    public static String getApiKey() {
        return System.getenv(API_KEY_NAME);
    }

    public Server() {
        this.ioWorkers = new IOWorker[IO_WORKER_COUNT];
        this.acceptPool = Executors.newSingleThreadExecutor();
        this.ioPool = Executors.newFixedThreadPool(IO_WORKER_COUNT);
        this.requestPool = Executors.newFixedThreadPool(REQUEST_WORKER_COUNT);
        this.commandPool = Executors.newSingleThreadExecutor();
        this.logger = new Logger(openLogFile());
        this.apiGson = createApiGson();
        this.cacheGson = createCacheGson();
        this.cache = createCache();
        CacheRequester cacheRequester = new CacheRequester(cache);
        this.httpClient = HttpClient.newHttpClient();
        HttpRequester httpRequester = new HttpRequester(ApiKey.from(getApiKey()), this.httpClient, apiGson, logger);
        this.foodRepository = new FoodDataRepository(httpRequester, cacheRequester);

        this.selector = null;
        this.server = null;
        this.acceptorWorker = null;
        this.commandWorker = null;
    }

    private Gson createApiGson() {
        return new GsonBuilder()
            .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
            .create();
    }

    private Gson createCacheGson() {
        return new GsonBuilder()
            .registerTypeAdapter(Instant.class, new InstantAdapter())
            .create();
    }

    private Cache createCache() {
        ReadWriteLock foodLock = new ReentrantReadWriteLock();
        ReadWriteLock queryLock = new ReentrantReadWriteLock();
        ReadWriteLock barcodeLock = new ReentrantReadWriteLock();

        FoodStorage foodStorage = new FoodStorage(foodLock, CACHE_TIME_TO_LIVE, cacheGson, logger);
        QueryStorage queryStorage = new QueryStorage(queryLock, cacheGson, logger);
        BarcodeStorage barcodeStorage = new BarcodeStorage(barcodeLock, cacheGson, logger);
        return new Cache(foodStorage, queryStorage, barcodeStorage);
    }

    private void createWorkers() {
        try {
            for (int i = 0; i < IO_WORKER_COUNT; i++) {
                ioWorkers[i] = new IOWorker(foodRepository, requestPool, apiGson, logger);
            }
        } catch (IOException e) {
            logger.logThrowable(e);
            throw new UncheckedIOException("There was an error creating a worker thread", e);
        }
    }

    private void startWorkers() {
        for (int i = 0; i < IO_WORKER_COUNT; i++) {
            ioPool.execute(ioWorkers[i]);
        }
    }

    private PrintWriter openLogFile() {
        String fileName = LocalDateTime.now().format(Logger.DATE_TIME_FORMATTER) + Logger.SUFFIX;
        Path logFile = Logger.LOG_DIRECTORY.resolve(fileName);
        BufferedWriter bufferedWriter;
        try {
            Files.createDirectories(Logger.LOG_DIRECTORY);
            bufferedWriter = Files.newBufferedWriter(logFile, StandardOpenOption.CREATE);
        } catch (IOException e) {
            System.err.println("Couldn't create a log file");
            e.printStackTrace(System.err);
            return null;
        }
        return new PrintWriter(bufferedWriter);
    }

    public void start() {
        try {
            createCacheDirectories();
            cache.setUp();

            server = ServerSocketChannel.open();
            server.configureBlocking(false);
            server.bind(new InetSocketAddress(SERVER_HOST, SERVER_PORT));
            logger.logMessage("Server bound to " + SERVER_HOST + ":" + SERVER_PORT);

            selector = Selector.open();
            server.register(selector, SelectionKey.OP_ACCEPT);

            createWorkers();

        } catch (IOException e) {
            logger.logThrowable(e);
            throw new UncheckedIOException("There was a problem starting the server!", e);
        }

        startWorkers();

        acceptorWorker = new AcceptorWorker(ioWorkers, selector, logger);
        acceptPool.execute(acceptorWorker);

        commandWorker = new ServerInputHandler(this, new Scanner(System.in));
        commandPool.execute(commandWorker);
    }

    private void createCacheDirectories() {
        Path cacheDirectory = Cache.CACHE_DIRECTORY;
        try {
            Files.createDirectories(cacheDirectory);
        } catch (IOException e) {
            logger.logThrowable(e);
            throw new UncheckedIOException("Couldn't create the cache directories", e);
        }
    }

    public void stop() {
        cleanup();
    }

    private void cleanup() {
        acceptorWorker.stop();
        acceptPool.shutdown();
        awaitPool(acceptPool, SHUTDOWN_POOL_TIMEOUT_SECONDS);

        NioUtils.closeSelector(selector, logger);

        for (IOWorker ioWorker : ioWorkers) {
            ioWorker.stop();
        }
        ioPool.shutdown();
        awaitPool(ioPool, SHUTDOWN_POOL_TIMEOUT_SECONDS);

        requestPool.shutdown();
        awaitPool(requestPool, SHUTDOWN_REQUEST_POOL_TIMEOUT_SECONDS);

        httpClient.shutdown();

        cache.compact();

        commandWorker.stop();
        commandPool.shutdown();

        logger.close();
    }

    private void awaitPool(ExecutorService pool, int timeout) {
        try {
            if (!pool.awaitTermination(timeout, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
