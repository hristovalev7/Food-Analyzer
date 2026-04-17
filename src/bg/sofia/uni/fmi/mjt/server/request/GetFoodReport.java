package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import com.google.gson.Gson;

import java.util.List;

public class GetFoodReport implements Request {
    private final int id;
    private final Gson gson;

    public GetFoodReport(int id, Gson gson) {
        this.id = id;
        this.gson = gson;
    }

    @Override
    public String request(FoodRepository repository) {
        Food food = repository.findById(id);
        if (food == null || food.isBlank()) {
            InvalidRequest invalidRequest = new InvalidRequest();
            return invalidRequest.request(null);
        }
        return gson.toJson(List.of(food));
    }
}
