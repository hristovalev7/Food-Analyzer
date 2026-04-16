package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;

import java.util.List;

public class CacheRequester implements Requester {
    //TODO: implement but fix cache first
    @Override
    public Food findById(int id) throws RequesterException {
        return null;
    }

    @Override
    public List<Food> findByKeywords(String query) throws RequesterException {
        return List.of();
    }

    public Food findByBarcode(String barcode) throws RequesterException {
        return null;
    }
}
