package bg.sofia.uni.fmi.mjt.server;

import bg.sofia.uni.fmi.mjt.api.requester.CacheRequester;
import bg.sofia.uni.fmi.mjt.api.requester.HttpRequester;
import bg.sofia.uni.fmi.mjt.server.repository.FoodDataRepository;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import bg.sofia.uni.fmi.mjt.server.thread.AcceptorWorker;
import bg.sofia.uni.fmi.mjt.server.thread.IOWorker;
import bg.sofia.uni.fmi.mjt.util.NioUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 7777;
    private static final int IO_WORKER_COUNT = 4;
    private static final int REQUEST_WORKER_COUNT = 200;
    private static final String API_KEY_NAME = "FOOD_API_KEY";

    private AcceptorWorker acceptorWorker;
    private final IOWorker[] ioWorkers;
    private final ExecutorService acceptPool;
    private final ExecutorService ioPool;
    private final ExecutorService requestPool;
    private final FoodRepository foodRepository;
    private Selector selector;

    public static String getApiKey() {
        return System.getenv(API_KEY_NAME);
    }

    public Server() {
        acceptorWorker = null;
        ioWorkers = new IOWorker[IO_WORKER_COUNT];
        acceptPool = Executors.newSingleThreadExecutor();
        ioPool = Executors.newFixedThreadPool(IO_WORKER_COUNT);
        requestPool = Executors.newFixedThreadPool(REQUEST_WORKER_COUNT);
        createWorkers();
        startWorkers();
        HttpRequester httpRequester = new HttpRequester(getApiKey(), HttpClient.newHttpClient());
        CacheRequester cacheRequester = new CacheRequester();
        foodRepository = new FoodDataRepository(httpRequester, cacheRequester);
        selector = null;
    }

    private void createWorkers() {
        try {
            for (int i = 0; i < IO_WORKER_COUNT; i++) {
                ioWorkers[i] = new IOWorker(foodRepository, requestPool);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("There was an error creating a worker thread", e);
        }
    }

    private void startWorkers() {
        for (int i = 0; i < IO_WORKER_COUNT; i++) {
            ioPool.execute(ioWorkers[i]);
        }
    }

    public void start() {
        try (ServerSocketChannel server = ServerSocketChannel.open()) {
            server.configureBlocking(false);
            server.bind(new InetSocketAddress(SERVER_HOST, SERVER_PORT));

            selector = Selector.open();
            server.register(selector, SelectionKey.OP_ACCEPT);

            acceptorWorker = new AcceptorWorker(ioWorkers, selector);
            acceptPool.execute(acceptorWorker);
        } catch (IOException e) {
            throw new UncheckedIOException("There was a problem starting the server!", e);
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        acceptPool.shutdown();
        ioPool.shutdown();
        requestPool.shutdown();

        acceptorWorker.stop();
        for (IOWorker ioWorker : ioWorkers) {
            ioWorker.stop();
        }

        NioUtils.closeChannels(selector);
        NioUtils.closeSelector(selector);
        //logger.close()
    }
}
