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
            try {
                SelectableChannel channel = key.channel();
                channel.close();
                //log
                System.out.println("Channel " + channel + " closed");
            } catch (IOException e) {
                //log
                e.printStackTrace();
            }
        }
        keys.clear();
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
