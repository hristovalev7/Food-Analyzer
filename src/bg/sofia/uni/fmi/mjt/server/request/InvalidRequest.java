package bg.sofia.uni.fmi.mjt.server.request;

public class InvalidRequest implements Request {
    private final String request;

    public InvalidRequest(String request) {
        this.request = request;
    }

    @Override
    public String request() {
        return "Invalid request: " + request;
    }
}
