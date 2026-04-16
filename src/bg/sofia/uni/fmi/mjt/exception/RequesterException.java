package bg.sofia.uni.fmi.mjt.exception;

public class RequesterException extends RuntimeException {
    public RequesterException(String message) {
        super(message);
    }

    public RequesterException(String message, Throwable cause) {
        super(message, cause);
    }
}
