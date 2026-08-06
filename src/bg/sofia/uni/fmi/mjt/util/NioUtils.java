package bg.sofia.uni.fmi.mjt.util;

import java.io.IOException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;

public class NioUtils {
    private NioUtils() {
    }

    public static void closeSelector(Selector selector, String source) {
        try {
            closeChannels(selector);
            String selectorName = selector.toString();
            selector.close();
            //log
            System.out.println(source.toUpperCase() + "Selector " + selectorName + " closed");
        } catch (IOException e) {
            //log
            e.printStackTrace();
        }
    }

    private static void closeChannels(Selector selector) {
        Set<SelectionKey> keys = selector.keys();
        for (SelectionKey key : keys) {
            SelectableChannel channel = key.channel();
            closeChannel(channel);
        }
    }

    private static void closeChannel(SelectableChannel channel) {
        try {
            String channelName = channel.toString();
            channel.close();
            System.out.println("Channel " + channelName + " closed");
        } catch (IOException e) {
            //log
            e.printStackTrace();
        }
    }
}
