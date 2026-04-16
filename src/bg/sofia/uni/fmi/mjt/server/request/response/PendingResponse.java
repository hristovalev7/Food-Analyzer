package bg.sofia.uni.fmi.mjt.server.request.response;

import java.nio.channels.SelectionKey;

public record PendingResponse(SelectionKey key, String response) {
    public static PendingResponse of(SelectionKey key, String response) {
        return new PendingResponse(key, response);
    }
}
