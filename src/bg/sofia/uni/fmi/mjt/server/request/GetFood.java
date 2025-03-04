package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import com.google.gson.Gson;

import java.util.List;

public class GetFood implements Request {
    private final String query;
    private final HttpRequester requester;

    public GetFood(String query, HttpRequester requester) {
        this.query = query;
        this.requester = requester;
    }

    @Override
    public String request() {
        Gson gson = new Gson();
        List<Food> foods = requester.findByKeywords(query);
        return gson.toJson(foods);
    }
}
