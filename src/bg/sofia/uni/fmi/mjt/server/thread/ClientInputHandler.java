package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.server.request.Request;
import bg.sofia.uni.fmi.mjt.server.request.parser.RequestParser;

import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.charset.StandardCharsets;

public class ClientInputHandler implements Runnable {
    private static final String ILLEGAL_CHARACTERS = "[^a-zA-Z0-9\\s-]";
    private final Selector selector;
    private final SelectionKey selectionKey;
    private final Requester requester;
    private final ByteBuffer buffer;

    public ClientInputHandler(Selector selector, SelectionKey selectionKey, Requester requester) {
        this.selector = selector;
        this.selectionKey = selectionKey;
        this.requester = requester;
        this.buffer = (ByteBuffer) selectionKey.attachment();
    }

    @Override
    public void run() {
        String clientInput = readFromBuffer();

        RequestParser requestParser = new RequestParser(requester);
        Request request = requestParser.parse(clientInput);
        String result = request.request();

        writeToBuffer(result);
        selectionKey.interestOps(SelectionKey.OP_WRITE);
        selector.wakeup();
    }

    private String readFromBuffer() {
        buffer.flip();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8)
            .strip()
            .replaceAll("//s+", "")
            .replaceAll(ILLEGAL_CHARACTERS, "");
    }

    private void writeToBuffer(String result) {
        buffer.clear();
        buffer.put(result.getBytes());
        buffer.put(System.lineSeparator().getBytes());
        buffer.flip();
    }
}
