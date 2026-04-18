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

        Food httpFood = httpRequester.findById(id);
        if (httpFood != null) {
            cacheRequester.saveFood(httpFood);
        }
        return httpFood;
    }

    @Override
    public List<Food> findByKeywords(String query) throws RequesterException {
        List<Food> cachedFoodList = cacheRequester.findByKeywords(query);
        if (cachedFoodList != null) {
            return cachedFoodList;
        }

        List<Food> httpFoodList = httpRequester.findByKeywords(query);
        if (httpFoodList != null) {
            cacheRequester.saveQuery(query, httpFoodList);
        }
        return httpFoodList;
    }

    @Override
    public Food findByBarcode(String barcode) throws RequesterException {
        return cacheRequester.findByBarcode(barcode);
    }
}
