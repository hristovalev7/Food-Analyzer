package bg.sofia.uni.fmi.mjt.server;
/*
import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.exception.ApiKeyNotFoundException;
import bg.sofia.uni.fmi.mjt.exception.ClientDisconnectedException;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import bg.sofia.uni.fmi.mjt.server.cache.FileCache;
import bg.sofia.uni.fmi.mjt.server.cache.MemoryCache;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import bg.sofia.uni.fmi.mjt.server.thread.ClientRequestHandler;
import bg.sofia.uni.fmi.mjt.server.thread.ServerInputHandler;
import com.google.gson.Gson;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerNIO {
    private static final Path LOG_DIRECTORY = Path.of("logs");
    private static final String SUFFIX = ".log";
    private static final int SERVER_PORT = 7777;
    private static final String SERVER_HOST = "localhost";
    private static final int BUFFER_SIZE = 4096000; //TODO: BUFFER_SIZE is too big
    private static final int WORKER_POOL_SIZE = 100;

    private boolean running;
    private Selector selector;
    private final Logger logger;
    private final ExecutorService consoleInputExecutor;
    private final ExecutorService requestExecutor;
    private final HttpRequester requester;

    public ServerNIO() {
        running = false;
        selector = null;
        BufferedWriter logFile = openLogger();
        logger = new Logger(logFile, System.out);
        consoleInputExecutor = Executors.newSingleThreadExecutor();
        requestExecutor = Executors.newFixedThreadPool(WORKER_POOL_SIZE);
        requester = new HttpRequester(getApiKey(), HttpClient.newHttpClient(), createCache(logger), logger);
    }

    private static BufferedWriter openLogger() {
        BufferedWriter logFile = null;
        String fileName = LocalDateTime.now().toString().replaceAll(":", "-");
        Path logPath = Path.of(LOG_DIRECTORY.toString(), fileName + SUFFIX);
        try {
            logFile = open(logPath);
        } catch (IOException e) {
            System.out.println("There was an error opening the log file: " + logPath);
        }
        return logFile;
    }

    private static Cache createCache(Logger logger) {
        FileCache fileCache = new FileCache(logger, new Gson());
        Map<String, Integer> barcodes = new HashMap<>();
        Set<Integer> ids = new HashSet<>();
        MemoryCache memoryCache = new MemoryCache(logger, barcodes, ids);
        Cache cache = new Cache(memoryCache, fileCache);
        cache.setUp();
        return cache;
    }

    private static BufferedWriter open(Path path) throws IOException {
        if (Files.exists(path)) {
            return null;
        }
        Files.createDirectories(path.getParent());
        return Files.newBufferedWriter(path, StandardCharsets.UTF_8);
    }

    private String getApiKey() {
        String apiKey = System.getenv("FOOD_API_KEY");
        if (apiKey == null) {
            throw new ApiKeyNotFoundException("FOOD_API_KEY environment variable is empty");
        }
        return apiKey;
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        logger.logMessage("Stopping the server");
        this.running = false;
        selector.wakeup();
    }

    public void start() {
        running = true;
        Scanner scanner = new Scanner(System.in);
        consoleInputExecutor.execute(new ServerInputHandler(this, scanner));
        logger.logMessage("Server started on port " + SERVER_PORT);

        try (ServerSocketChannel serverSocketChannel = ServerSocketChannel.open(); scanner) {
            serverSocketChannel.bind(new InetSocketAddress(SERVER_HOST, SERVER_PORT));
            serverSocketChannel.configureBlocking(false);

            selector = Selector.open();
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

            while (running) {
                iterateChannels();
            }
        } catch (IOException e) {
            String message = "There was a problem starting the server";
            logger.logMessage(message);
            logger.logException(e);
            throw new UncheckedIOException("There was a problem starting the server", e);
        } finally {
            cleanup();
        }
    }

    private void iterateChannels() throws IOException {
        int readyChannels = selector.select();
        if (readyChannels == 0) {
            return;
        }

        Set<SelectionKey> selectedKeys = selector.selectedKeys();
        Iterator<SelectionKey> iterator = selectedKeys.iterator();
        while (iterator.hasNext()) {
            SelectionKey key = iterator.next();

            if (key.isAcceptable()) {
                handleAcceptable(key);
            } else if (key.isReadable()) {
                handleReadable(key);
            } else if (key.isWritable()) {
                handleWritable(key);
            }

            iterator.remove();
        }
    }

    private void handleAcceptable(SelectionKey key) {
        ServerSocketChannel keyChannel = (ServerSocketChannel) key.channel();
        acceptChannel(keyChannel);
    }

    private void acceptChannel(ServerSocketChannel serverSocketChannel) {
        SocketChannel acceptedChannel;

        try {
            ByteBuffer channelBuffer = ByteBuffer.allocate(BUFFER_SIZE);
            acceptedChannel = serverSocketChannel.accept();
            acceptedChannel.configureBlocking(false);
            acceptedChannel.register(selector, SelectionKey.OP_READ);
            acceptedChannel.keyFor(selector).attach(channelBuffer);

            logger.logMessage("Accepted connection from " + acceptedChannel.getRemoteAddress());
        } catch (IOException e) {
            logger.logException(e);
        }
    }

    private void handleReadable(SelectionKey key) {
        SocketChannel socketChannel = (SocketChannel) key.channel();
        ByteBuffer channelBuffer = (ByteBuffer) key.attachment();
        //TODO: Partial commands aren't handled
        // e.g "get-f" and then "ood\n" will result in two failed commands
        // check for "\n" and parse everything up to "\n"
        // repeat until no "\n" are present
        channelBuffer.clear();

        try {
            readFromChannel(socketChannel, channelBuffer);
            Thread thread = new ClientRequestHandler(selector, key, requester, logger);
            thread.setName(socketChannel.getRemoteAddress().toString());
            requestExecutor.execute(thread);
        } catch (ClientDisconnectedException e) {
            logger.logMessage(e.getMessage());
            closeChannel(key);
        } catch (IOException e) {
            logger.logException(e);
            closeChannel(key);
        }
    }

    private void readFromChannel(SocketChannel socketChannel, ByteBuffer channelBuffer) throws IOException {
        int read = socketChannel.read(channelBuffer);
        if (read < 0) {
            throw new ClientDisconnectedException("Client " + socketChannel.getRemoteAddress() + " disconnected");
        }
    }

    private void handleWritable(SelectionKey key) {
        SocketChannel socketChannel = (SocketChannel) key.channel();
        ByteBuffer channelBuffer = (ByteBuffer) key.attachment();

        try {
            writeToChannel(socketChannel, channelBuffer);
            key.interestOps(SelectionKey.OP_READ);
        } catch (IOException e) {
            logger.logException(e);
            closeChannel(key);
        }
    }

    private void writeToChannel(SocketChannel socketChannel, ByteBuffer channelBuffer) throws IOException {
        while (channelBuffer.hasRemaining()) {
            socketChannel.write(channelBuffer);
        }
        channelBuffer.clear();
    }

    private void cleanup() {
        consoleInputExecutor.shutdown();
        requestExecutor.shutdown();
        closeChannels();
        closeSelector();
        logger.close();
    }

    private void closeChannels() {
        Set<SelectionKey> selectedKeys = selector.keys();
        for (SelectionKey key : selectedKeys) {
            closeChannel(key);
        }
    }

    private void closeChannel(SelectionKey key) {
        try {
            key.channel().close();
            logger.logMessage("Channel closed");
        } catch (IOException e) {
            logger.logException(e);
        }
    }

    private void closeSelector() {
        try {
            logger.logMessage("Selector closed");
            selector.close();
        } catch (IOException e) {
            logger.logException(e);
        }
    }
}
*/