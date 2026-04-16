package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import com.google.gson.Gson;

import java.util.List;

public class GetFoodByBarcode implements Request {
    private final String barcode;

    public GetFoodByBarcode(String barcode) {
        this.barcode = barcode;
    }

    @Override
    public String request(FoodRepository repository) {
        Gson gson = new Gson();
        Food food = repository.findByBarcode(barcode);
        if (food == null) {
            InvalidRequest invalidRequest = new InvalidRequest();
            return invalidRequest.request(null);
        }
        return gson.toJson(List.of(food));
    }
}
