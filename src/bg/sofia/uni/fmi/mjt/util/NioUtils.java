package bg.sofia.uni.fmi.mjt.util;

import bg.sofia.uni.fmi.mjt.server.logger.Logger;

import java.io.IOException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;

public class NioUtils {
    private NioUtils() {
    }

    public static void closeSelector(Selector selector, Logger logger) {
        try {
            closeChannels(selector, logger);
            String selectorName = selector.toString();
            selector.close();
            logger.logMessage("Selector " + selectorName + " closed");
        } catch (IOException e) {
            logger.logMessage("There was an error closing a selector");
            logger.logThrowable(e);
        }
    }

    private static void closeChannels(Selector selector, Logger logger) {
        Set<SelectionKey> keys = selector.keys();
        for (SelectionKey key : keys) {
            SelectableChannel channel = key.channel();
            closeChannel(channel, logger);
        }
    }

    public static void closeChannel(SelectableChannel channel, Logger logger) {
        try {
            String channelName = channel.toString();
            channel.close();
            System.out.println("Channel " + channelName + " closed");
        } catch (IOException e) {
            logger.logMessage("There was an error closing a channel");
            logger.logThrowable(e);
        }
    }
}
