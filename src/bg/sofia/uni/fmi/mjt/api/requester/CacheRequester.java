package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;

import java.util.List;

public class CacheRequester implements Requester {
    private final Cache cache;

    public CacheRequester(Cache cache) {
        this.cache = cache;
    }

    @Override
    public Food findById(int id) throws RequesterException {
        return cache.getById(id)
            .orElse(null);
    }

    @Override
    public List<Food> findByKeywords(String query) throws RequesterException {
        return cache.getByQuery(query)
            .orElse(null);
    }

    public Food findByBarcode(String barcode) throws RequesterException {
        return cache.getByBarcode(barcode)
            .orElse(null);
    }

    public void saveFood(Food food) {
        cache.saveFood(food);
    }

    public void saveQuery(String query, List<Food> foodList) {
        cache.saveQuery(query, foodList);
    }
}
