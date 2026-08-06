package bg.sofia.uni.fmi.mjt.server;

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
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Server {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 7777;
    private static final int IO_WORKER_COUNT = 4;
    private static final int REQUEST_WORKER_COUNT = 200;
    private static final Duration CACHE_TIME_TO_LIVE = Duration.ofDays(1);
    private static final String API_KEY_NAME = "FOOD_API_KEY";

    private final IOWorker[] ioWorkers;
    private final ExecutorService acceptPool;
    private final ExecutorService ioPool;
    private final ExecutorService requestPool;
    private final ExecutorService logPool;
    private final ExecutorService commandPool;
    private final Scanner commandInput;
    private final Logger logger;
    private final FoodRepository foodRepository;
    private final Gson gson;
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
        this.logPool = Executors.newSingleThreadExecutor();
        this.commandPool = Executors.newSingleThreadExecutor();
        this.commandInput = new Scanner(System.in);
        this.logger = new Logger(openLogFile(), logPool);
        this.gson = new GsonBuilder()
            .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
            .registerTypeAdapter(Instant.class, new InstantAdapter())
            .create();
        createCacheDirectories();
        CacheRequester cacheRequester = createCacheRequester();
        HttpRequester httpRequester = new HttpRequester(getApiKey(), HttpClient.newHttpClient(), gson, logger);
        this.foodRepository = new FoodDataRepository(httpRequester, cacheRequester);
        createWorkers();
        startWorkers();
        this.selector = null;
        this.server = null;
        this.acceptorWorker = null;
        this.commandWorker = null;
    }

    private void createWorkers() {
        try {
            for (int i = 0; i < IO_WORKER_COUNT; i++) {
                ioWorkers[i] = new IOWorker(foodRepository, requestPool, gson, logger);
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

    private CacheRequester createCacheRequester() {
        ReadWriteLock foodLock = new ReentrantReadWriteLock();
        ReadWriteLock queryLock = new ReentrantReadWriteLock();
        ReadWriteLock barcodeLock = new ReentrantReadWriteLock();

        FoodStorage foodStorage = new FoodStorage(foodLock, CACHE_TIME_TO_LIVE, gson, logger);
        QueryStorage queryStorage = new QueryStorage(queryLock, gson, logger);
        BarcodeStorage barcodeStorage = new BarcodeStorage(barcodeLock, gson, logger);
        Cache cache = new Cache(foodStorage, queryStorage, barcodeStorage);
//        cache.setUp();

        return new CacheRequester(cache);
    }

    public void start() {
        try {
            server = ServerSocketChannel.open();
            server.configureBlocking(false);
            server.bind(new InetSocketAddress(SERVER_HOST, SERVER_PORT));
            logger.logMessage("Server bound to " + SERVER_HOST + ":" + SERVER_PORT);

            selector = Selector.open();
            server.register(selector, SelectionKey.OP_ACCEPT);

            acceptorWorker = new AcceptorWorker(ioWorkers, selector, logger);
            acceptPool.execute(acceptorWorker);

            commandWorker = new ServerInputHandler(this, commandInput);
            commandPool.execute(commandWorker);
        } catch (IOException e) {
            logger.logThrowable(e);
            throw new UncheckedIOException("There was a problem starting the server!", e);
        }
    }

    private void createCacheDirectories() {
        Path cacheDirectory = Cache.CACHE_DIRECTORY;
        try {
            Files.createDirectories(cacheDirectory);
        } catch (IOException e) {
            logger.logThrowable(e);
            throw new RuntimeException(e);
        }
    }

    public void stop() {
        cleanup();
    }

    private void cleanup() {
        acceptorWorker.stop();
        acceptPool.shutdown();

        requestPool.shutdown();
        for (IOWorker ioWorker : ioWorkers) {
            ioWorker.stop();
        }
        ioPool.shutdown();

        NioUtils.closeSelector(selector, "Server ");

        commandWorker.stop();
        commandPool.shutdown();

        logPool.shutdown();
        commandInput.close();
    }
}
