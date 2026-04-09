package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import bg.sofia.uni.fmi.mjt.server.request.InvalidRequest;
import bg.sofia.uni.fmi.mjt.server.request.Request;
import bg.sofia.uni.fmi.mjt.server.request.parser.RequestParser;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.charset.StandardCharsets;

public class ClientRequestHandler extends Thread {
    private static final String ILLEGAL_CHARACTERS = "[^a-zA-Z0-9\\s-]";
    private final Selector selector;
    private final SelectionKey selectionKey;
    private final HttpRequester requester;
    private final ByteBuffer buffer;
    private final Logger logger;

    public ClientRequestHandler(Selector selector, SelectionKey selectionKey, HttpRequester requester, Logger logger) {
        this.selector = selector;
        this.selectionKey = selectionKey;
        this.requester = requester;
        this.buffer = (ByteBuffer) selectionKey.attachment();
        this.logger = logger;
    }

    @Override
    public void run() {
        String clientInput = readFromBuffer();

        RequestParser requestParser = new RequestParser(requester, logger);
        logger.logMessage("Client " + this.getName() + " executed request: " + clientInput);
        Request request = requestParser.parse(clientInput);
        String result = request.request();

        writeToBuffer(result);
        logger.logMessage("Client " + this.getName() + " received a response");
        selectionKey.interestOps(SelectionKey.OP_WRITE);
        selector.wakeup();
    }

    private String readFromBuffer() {
        buffer.flip();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8)
            .strip()
            .replaceAll(ILLEGAL_CHARACTERS, "");
    }

    private void writeToBuffer(String result) {
        buffer.clear();
        try {
            buffer.put(result.getBytes());
            buffer.put(System.lineSeparator().getBytes());
        } catch (BufferOverflowException e) {
            logger.logException(e);
            handleOverflow();
        }
        buffer.flip();
    }

    private void handleOverflow() {
        Request invalidRequest = new InvalidRequest();
        String response = invalidRequest.request();
        buffer.clear();
        buffer.put(response.getBytes());
        buffer.put(System.lineSeparator().getBytes());
    }
}
