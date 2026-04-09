package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.util.NioUtils;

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
    private static final int BUFFER_SIZE = 8192;

    private final ExecutorService requestWorkerExecutor;
    private final Selector selector;
    private final Queue<SocketChannel> newConnections;
    private volatile boolean isRunning;

    public IOWorker(ExecutorService requestWorkerExecutor) throws IOException {
        this.requestWorkerExecutor = requestWorkerExecutor;
        this.selector = Selector.open();
        this.newConnections = new ConcurrentLinkedQueue<>();
        this.isRunning = false;
    }

    public void addConnection(SocketChannel channel) {
        newConnections.add(channel);
        selector.wakeup();
    }

    @Override
    public void run() {
        isRunning = true;
        while (isRunning) {
            registerNewConnections();
            try {
                iterateChannels();
            } catch (IOException e) {
                //log
                e.printStackTrace();
            }
        }
        NioUtils.closeChannels(selector);
        NioUtils.closeSelector(selector);
    }

    private void registerNewConnections() {
        SocketChannel channel;
        while (!newConnections.isEmpty()) {
            channel = newConnections.poll();
            try {
                SelectionKey key = channel.register(selector, SelectionKey.OP_READ);
                ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
                key.attach(buffer);
            } catch (ClosedChannelException e) {
                throw new RuntimeException("Tried registering a closed channel in the IOWorker selector", e);
            }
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
                System.out.println("The key " + clientKey + " shouldn't even be registered in this selector");
                //log somehting is wrong there shouldn't be keys that are not OP_READ or OP_WRITE
            }

            keyIterator.remove();
        }
    }

    private void handleReadable(SelectionKey clientKey) throws IOException {
        ByteBuffer buffer = (ByteBuffer) clientKey.attachment();
        SocketChannel client = (SocketChannel) clientKey.channel();

        int bytesRead = client.read(buffer);
        if (bytesRead == -1) {
            client.close();
            clientKey.cancel();
            return;
        }
        //if client sends a message that is too big channel.close(), key.cancel(), return
        if (bytesRead == 0) {
            return;
        }
    }

    private void handleWriteable(SelectionKey clientKey) {

    }

    public void stop() {
        isRunning = false;
        selector.wakeup();
    }
}
