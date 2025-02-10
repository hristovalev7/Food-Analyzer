package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import com.google.gson.Gson;

import java.util.Arrays;
import java.util.List;

public class GetFood implements Request {
    private final List<String> arguments;
    private final Requester requester;

    public GetFood(String arguments, Requester requester) {
        this.arguments = Arrays.stream(arguments.split(" ")).toList();
        this.requester = requester;
    }

    @Override
    public String request() {
        Gson gson = new Gson();
        List<Food> foods = requester.findByKeywords(arguments);
        return gson.toJson(foods);
    }
}
