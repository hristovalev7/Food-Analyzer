package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import com.google.gson.Gson;

import java.util.List;

public class GetFood implements Request {
    private final String query;
    private final Gson gson;

    public GetFood(String query, Gson gson) {
        this.query = query;
        this.gson = gson;
    }

    @Override
    public String request(FoodRepository repository) {
        List<Food> foods = repository.findByKeywords(query);
        return gson.toJson(foods);
    }
}
