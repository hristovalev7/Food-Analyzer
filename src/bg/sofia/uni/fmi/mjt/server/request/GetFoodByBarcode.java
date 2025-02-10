package bg.sofia.uni.fmi.mjt.server.request;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import com.google.gson.Gson;

public class GetFoodByBarcode implements Request {
    private final String barcode;
    private final Requester requester;

    public GetFoodByBarcode(String barcode, Requester requester) {
        this.barcode = barcode;
        this.requester = requester;
    }

    @Override
    public String request() {
        //TODO: Gets the id from the InMemoryCahe (aka the Map from barcode -> fdcId)
        Gson gson = new Gson();
        int id = 0;
        Food food = requester.findById(id);
        return gson.toJson(food);
    }
}
