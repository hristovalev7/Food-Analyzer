package bg.sofia.uni.fmi.mjt.server.request;

public class InvalidRequest implements Request {
    private static final String EMPTY_RESPONSE = "[]";

    public InvalidRequest() {
    }

    @Override
    public String request() {
        return EMPTY_RESPONSE;
    }
}
