package bg.sofia.uni.fmi.mjt.exception;

public class CorruptedCacheException extends RuntimeException {
    public CorruptedCacheException(String message) {
        super(message);
    }

    public CorruptedCacheException(String message, Throwable cause) {
        super(message, cause);
    }
}
