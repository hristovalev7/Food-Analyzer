package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import com.google.gson.Gson;

import java.util.List;

public class GetFoodReport implements Request {
    private final int id;

    public GetFoodReport(int id) {
        this.id = id;
    }

    @Override
    public String request(FoodRepository repository) {
        Gson gson = new Gson();
        Food food = repository.findById(id);
        if (food == null || food.isBlank()) {
            InvalidRequest invalidRequest = new InvalidRequest();
            return invalidRequest.request(null);
        }
        return gson.toJson(List.of(food));
    }
}
