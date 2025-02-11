package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import com.google.gson.Gson;

import java.util.List;

public class GetFoodReport implements Request {
    private final int id;
    private final Requester requester;

    public GetFoodReport(int id, Requester requester) {
        this.id = id;
        this.requester = requester;
    }

    @Override
    public String request() {
        Gson gson = new Gson();
        Food food = requester.findById(id);
        return gson.toJson(List.of(food));
    }
}
