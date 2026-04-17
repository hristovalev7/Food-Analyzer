package bg.sofia.uni.fmi.mjt.util;

import java.io.IOException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;

public class NioUtils {
    private NioUtils() {
    }

    public static void closeChannels(Selector selector) {
        Set<SelectionKey> keys = selector.keys();
        for (SelectionKey key : keys) {
            SelectableChannel channel = key.channel();
            closeChannel(channel);
        }
        keys.clear();
    }

    public static void closeChannel(SelectableChannel channel) {
        try {
            channel.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void closeSelector(Selector selector) {
        try {
            selector.close();
            //log
            System.out.println("Selector " + selector + " closed");
        } catch (IOException e) {
            //log
            e.printStackTrace();
        }
    }
}
