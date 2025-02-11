package bg.sofia.uni.fmi.mjt.server;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.exception.ApiKeyNotFoundException;
import bg.sofia.uni.fmi.mjt.exception.ClientDisconnectedException;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import bg.sofia.uni.fmi.mjt.server.thread.ClientInputHandler;
import bg.sofia.uni.fmi.mjt.server.thread.ServerInputHandler;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.net.http.HttpClient;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerNIO {
    private static final int SERVER_PORT = 7777;
    private static final String SERVER_HOST = "localhost";
    private static final int BUFFER_SIZE = 409600;

    private boolean running;
    private Selector selector;
    private final Logger logger;
    private final ExecutorService inputExecutor;
    private final ExecutorService requesterExecutor;
    private final Requester requester;

    public ServerNIO() {
        running = false;
        selector = null;
        logger = new Logger();
        inputExecutor = Executors.newSingleThreadExecutor();
        requesterExecutor = Executors.newCachedThreadPool();
        requester = new Requester(getApiKey(), HttpClient.newHttpClient(), new Cache(logger), logger);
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

    public Logger getLogger() {
        return logger;
    }

    public void stop() {
        logger.log("Stopping the server");
        this.running = false;
        selector.wakeup();
    }

    public void start() {
        running = true;
        inputExecutor.execute(new ServerInputHandler(this));
        logger.log("Server started on port " + SERVER_PORT);
        try (ServerSocketChannel serverSocketChannel = ServerSocketChannel.open()) {
            serverSocketChannel.bind(new InetSocketAddress(SERVER_HOST, SERVER_PORT));
            serverSocketChannel.configureBlocking(false);

            selector = Selector.open();
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

            while (running) {
                iterateChannels();
            }
        } catch (IOException e) {
            String message = "There was a problem starting the server";
            logger.log(message);
            throw new UncheckedIOException(message, e);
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

            logger.log("Accepted connection from " + acceptedChannel.getRemoteAddress());
        } catch (IOException e) {
            logger.log(e.getMessage() + System.lineSeparator() + Arrays.toString(e.getStackTrace()));
        }
    }

    private void handleReadable(SelectionKey key) {
        SocketChannel socketChannel = (SocketChannel) key.channel();
        ByteBuffer channelBuffer = (ByteBuffer) key.attachment();
        channelBuffer.clear();

        try {
            readFromChannel(socketChannel, channelBuffer);
            requesterExecutor.execute(new ClientInputHandler(selector, key, requester));
            //TODO: edin catch s logger.log(e) i closeChannel(key)
        } catch (ClientDisconnectedException e) {
            logger.log(e.getMessage());
            closeChannel(key);
        } catch (SocketException e) {
            logger.log("There was a problem with the client: " + e.getMessage());
            closeChannel(key);
        } catch (IOException e) {
            logger.log(e.getMessage() + System.lineSeparator() + Arrays.toString(e.getStackTrace()));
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
            logger.log(e.getMessage() + System.lineSeparator() + Arrays.toString(e.getStackTrace()));
            closeChannel(key);
        }
    }

    private void writeToChannel(SocketChannel socketChannel, ByteBuffer channelBuffer) throws IOException {
        socketChannel.write(channelBuffer);
        channelBuffer.clear();
    }

    private void cleanup() {
        inputExecutor.shutdown();
        requesterExecutor.shutdown();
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
            logger.log("Channel closed");
        } catch (IOException e) {
            logger.log(e.getMessage() + System.lineSeparator() + Arrays.toString(e.getStackTrace()));
        }
    }

    private void closeSelector() {
        try {
            logger.log("Selector closed");
            selector.close();
        } catch (IOException e) {
            logger.log(e.getMessage() + System.lineSeparator() + Arrays.toString(e.getStackTrace()));
        }
    }
}
