package bg.sofia.uni.fmi.mjt.exception;

import java.io.IOException;

public class ClientDisconnectedException extends IOException {
    public ClientDisconnectedException(String message) {
        super(message);
    }

    public ClientDisconnectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
