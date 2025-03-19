package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import com.google.gson.Gson;

import java.util.List;

public class GetFoodByBarcode implements Request {
    private final String barcode;
    private final HttpRequester requester;

    public GetFoodByBarcode(String barcode, HttpRequester requester) {
        this.barcode = barcode;
        this.requester = requester;
    }

    @Override
    public String request() {
        Food food = requester.findByBarcode(barcode);
        return handleResponse(food);
    }

    private String handleResponse(Food food) {
        if (food == null) {
            InvalidRequest invalidRequest = new InvalidRequest();
            return invalidRequest.request();
        }
        Gson gson = new Gson();
        return gson.toJson(List.of(food));
    }
}
