package bg.sofia.uni.fmi.mjt.server.repository;

import bg.sofia.uni.fmi.mjt.api.requester.CacheRequester;
import bg.sofia.uni.fmi.mjt.api.requester.HttpRequester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;

import java.util.List;

public class FoodDataRepository implements FoodRepository {
    private final HttpRequester httpRequester;
    private final CacheRequester cacheRequester;

    public FoodDataRepository(HttpRequester httpRequester, CacheRequester cacheRequester) {
        this.httpRequester = httpRequester;
        this.cacheRequester = cacheRequester;
    }

    @Override
    public Food findById(int id) throws RequesterException {
        Food cachedFood = cacheRequester.findById(id);
        if (cachedFood != null) {
            return cachedFood;
        }
        return httpRequester.findById(id);
    }

    @Override
    public List<Food> findByKeywords(String query) throws RequesterException {
        List<Food> cachedFoods = cacheRequester.findByKeywords(query);
        if (cachedFoods != null) {
            return cachedFoods;
        }
        return httpRequester.findByKeywords(query);
    }

    @Override
    public Food findByBarcode(String barcode) throws RequesterException {
        return cacheRequester.findByBarcode(barcode);
    }
}
