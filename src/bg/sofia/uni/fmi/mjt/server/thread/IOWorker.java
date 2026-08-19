package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import bg.sofia.uni.fmi.mjt.server.request.response.PendingResponse;
import bg.sofia.uni.fmi.mjt.util.NioUtils;
import com.google.gson.Gson;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;

public class IOWorker implements Runnable {
    private static final int BUFFER_SIZE = 81920;
    private static final char DELIMITER = '\0';

    private final FoodRepository foodRepository;
    private final ExecutorService requestWorkerPool;
    private final Selector selector;
    private final Queue<SocketChannel> newConnections;
    private final Queue<PendingResponse> pendingResponses;
    private final Gson gson;
    private final Logger logger;
    private volatile boolean isRunning;

    public IOWorker(FoodRepository foodRepository, ExecutorService requestWorkerPool, Gson gson, Logger logger)
        throws IOException {
        this.foodRepository = foodRepository;
        this.requestWorkerPool = requestWorkerPool;
        this.selector = Selector.open();
        this.newConnections = new ConcurrentLinkedQueue<>();
        this.pendingResponses = new ConcurrentLinkedQueue<>();
        this.gson = gson;
        this.logger = logger;
        this.isRunning = true;
    }

    public void addConnection(SocketChannel channel) {
        newConnections.add(channel);
        selector.wakeup();
    }

    public void addResponse(SelectionKey key, String response) {
        pendingResponses.add(PendingResponse.of(key, response));
        selector.wakeup();
    }

    @Override
    public void run() {
        while (isRunning) {
            drainNewConnections();
            drainPendingResponses();
            try {
                iterateChannels();
            } catch (IOException e) {
                logger.logThrowable(e);
            }
        }
        closeUnregisteredConnections();
        NioUtils.closeSelector(selector, logger, "IOWorker ");
    }

    private void drainNewConnections() {
        SocketChannel channel;
        while (!newConnections.isEmpty()) {
            channel = newConnections.poll();
            try {
                SelectionKey key = channel.register(selector, SelectionKey.OP_READ);
                ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
                Attachment attachment = new Attachment(buffer, null);
                key.attach(attachment);
            } catch (ClosedChannelException e) {
                logger.logMessage("Tried registering a closed channel in the IOWorker selector");
                logger.logThrowable(e);
            }
        }
    }

    private void drainPendingResponses() {
        PendingResponse pendingResponse;
        while (!pendingResponses.isEmpty()) {
            pendingResponse = pendingResponses.poll();
            SelectionKey clientKey = pendingResponse.key();
            if (!clientKey.isValid()) {
                continue;
            }

            Attachment attachment = (Attachment) clientKey.attachment();
            attachment.setPendingResponse(pendingResponse.response());
            clientKey.interestOps(SelectionKey.OP_WRITE);
        }
    }

    private void iterateChannels() throws IOException {
        int readyChannels = selector.select();
        if (readyChannels == 0) {
            return;
        }

        Set<SelectionKey> keys = selector.selectedKeys();
        Iterator<SelectionKey> keyIterator = keys.iterator();
        while (keyIterator.hasNext()) {
            SelectionKey clientKey = keyIterator.next();

            if (clientKey.isReadable()) {
                handleReadable(clientKey);
            } else if (clientKey.isWritable()) {
                handleWriteable(clientKey);
            } else {
                logger.logMessage("The key " + clientKey + " shouldn't even be registered in this selector");
            }

            keyIterator.remove();
        }
    }

    private void handleReadable(SelectionKey clientKey) throws IOException {
        Attachment attachment = (Attachment) clientKey.attachment();
        ByteBuffer buffer = attachment.getBuffer();
        SocketChannel client = (SocketChannel) clientKey.channel();

        if (shouldSkip(clientKey, client, buffer)) {
            return;
        }

        buffer.flip();
        int delimiterIndex = readFromBuffer(buffer);

        if (delimiterIndex == -1) {
            buffer.compact();
        } else {
            byte[] bytes = new byte[delimiterIndex];
            buffer.get(bytes);
            String clientInput = new String(bytes);
            buffer.clear();
            ClientRequestWorker requestWorker =
                new ClientRequestWorker(foodRepository, clientInput, clientKey, this);
            requestWorkerPool.execute(requestWorker);
        }
    }

    private boolean shouldSkip(SelectionKey clientKey, SocketChannel client, ByteBuffer buffer) throws IOException {
        int bytesRead = client.read(buffer);
        if (bytesRead == -1) {
            client.close();
            clientKey.cancel();
            return true;
        }
        return bytesRead == 0;
    }

    private int readFromBuffer(ByteBuffer buffer) {
        int delimiterIndex = -1;
        for (int i = buffer.position(); i < buffer.limit(); i++) {
            if (buffer.get(i) == DELIMITER) {
                delimiterIndex = i;
            }
        }

        return delimiterIndex;
    }

    private void handleWriteable(SelectionKey clientKey) throws IOException {
        SocketChannel clientChannel = (SocketChannel) clientKey.channel();
        Attachment attachment = (Attachment) clientKey.attachment();
        ByteBuffer buffer = attachment.getBuffer();
        String response = attachment.getPendingResponse();

        //TODO: remove me
        System.out.println(clientChannel);

        if (buffer.position() == 0) {
            byte[] responseBytes = response.getBytes();
            buffer.put(responseBytes);
            buffer.put(System.lineSeparator().getBytes());
            buffer.flip();
        }
        clientChannel.write(buffer);

        if (!buffer.hasRemaining()) {
            buffer.clear();
            clientKey.interestOps(SelectionKey.OP_READ);
        }
    }

    private void closeUnregisteredConnections() {
        SocketChannel socketChannel = newConnections.poll();
        while (socketChannel != null) {
            NioUtils.closeChannel(socketChannel, logger);
            socketChannel = newConnections.poll();
        }
    }

    public Gson getGson() {
        return gson;
    }

    public Logger getLogger() {
        return logger;
    }

    public void stop() {
        isRunning = false;
        selector.wakeup();
    }
}
