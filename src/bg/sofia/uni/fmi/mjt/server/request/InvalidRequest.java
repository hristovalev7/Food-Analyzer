package bg.sofia.uni.fmi.mjt.server.request;

public class InvalidRequest implements Request {
    public InvalidRequest() {
    }

    @Override
    public String request() {
        return "[]";
    }
}
