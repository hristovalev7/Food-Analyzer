package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;

public interface Request {
    String request(FoodRepository repository);
}
