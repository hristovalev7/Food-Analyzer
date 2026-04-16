package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import com.google.gson.Gson;

import java.util.List;

public class GetFood implements Request {
    private final String query;

    public GetFood(String query) {
        this.query = query;
    }

    @Override
    public String request(FoodRepository repository) {
        Gson gson = new Gson();
        List<Food> foods = repository.findByKeywords(query);
        return gson.toJson(foods);
    }
}
