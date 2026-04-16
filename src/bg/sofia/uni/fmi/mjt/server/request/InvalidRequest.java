package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;

public class InvalidRequest implements Request {
    private static final String EMPTY_RESPONSE = "[]";

    @Override
    public String request(FoodRepository repository) {
        return EMPTY_RESPONSE;
    }

    public String request() {
        return EMPTY_RESPONSE;
    }
}
