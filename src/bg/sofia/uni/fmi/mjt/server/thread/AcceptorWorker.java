package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.util.NioUtils;

import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class AcceptorWorker implements Runnable {
    private final IOWorker[] ioWorkers;
    private final Selector selector;
    private int nextWorker;
    private volatile boolean isRunning;

    public AcceptorWorker(IOWorker[] ioWorkers, Selector selector) {
        this.ioWorkers = ioWorkers;
        this.selector = selector;
        nextWorker = 0;
        isRunning = false;
    }

    @Override
    public void run() {
        isRunning = true;
        while (isRunning) {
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

    private void iterateChannels() throws IOException {
        int readyChannels = selector.select();
        if (readyChannels == 0) {
            return;
        }

        Set<SelectionKey> keys = selector.selectedKeys();
        Iterator<SelectionKey> keyIterator = keys.iterator();
        while (keyIterator.hasNext()) {
            SelectionKey key = keyIterator.next();
            if (key.isAcceptable()) {
                handleAcceptable(key);
            }
            keyIterator.remove();
        }
    }

    private void handleAcceptable(SelectionKey key) {
        try {
            ServerSocketChannel serverSocketChannel = (ServerSocketChannel) key.channel();
            //log
            SocketChannel clientChannel = serverSocketChannel.accept();
            clientChannel.configureBlocking(false);

            ioWorkers[nextWorker].addConnection(clientChannel);
            nextWorker = (nextWorker + 1) % ioWorkers.length;
        } catch (IOException e) {
            //log
            e.printStackTrace();
        }
    }

    public void stop() {
        isRunning = false;
        selector.wakeup();
    }
}
