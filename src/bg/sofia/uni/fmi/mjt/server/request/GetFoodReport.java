package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import com.google.gson.Gson;

import java.util.List;

public class GetFoodReport implements Request {
    private final int id;
    private final HttpRequester requester;

    public GetFoodReport(int id, HttpRequester requester) {
        this.id = id;
        this.requester = requester;
    }

    @Override
    public String request() {
        Food food = requester.findById(id);
        return handleResponse(food);
    }

    private String handleResponse(Food food) {
        if (food == null || food.isBlank()) {
            InvalidRequest request = new InvalidRequest();
            return request.request();
        }
        Gson gson = new Gson();
        return gson.toJson(List.of(food));
    }
}
