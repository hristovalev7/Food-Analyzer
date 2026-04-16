package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.entry.CacheEntry;
import bg.sofia.uni.fmi.mjt.server.cache.storage.BarcodeStorage;
import bg.sofia.uni.fmi.mjt.server.cache.storage.FoodStorage;
import bg.sofia.uni.fmi.mjt.server.cache.storage.QueryStorage;

import java.util.List;
import java.util.Optional;

public class Cache {
    private final FoodStorage foodStorage;
    private final QueryStorage queryStorage;
    private final BarcodeStorage barcodeStorage;

    public Cache(FoodStorage foodStorage, QueryStorage queryStorage, BarcodeStorage barcodeStorage) {
        this.foodStorage = foodStorage;
        this.queryStorage = queryStorage;
        this.barcodeStorage = barcodeStorage;
    }

    public void setUp() {
//        fileCache.createDirectories();
//        fileCache.loadCache(memoryCache);
    }

    public synchronized Food getById(int id) {
        Optional<CacheEntry<Food>> food = foodStorage.get(id);
        if (food.isPresent() && !food.get().isExpired()) {
            return food.get().value();
        } else {
            return null;
        }

        if (!memoryCache.hasFoodWithID(id)) {
            return null;
        }
        return fileCache.getFoodByID(id);
    }

    public synchronized List<Food> getByQuery(String query) {
        return fileCache.getFoodByQuery(query);
    }

    public synchronized void cacheQuery(String query, List<Food> foods) {
        memoryCache.save(foods);
        fileCache.save(query, foods);
    }

    public synchronized void cacheFood(Food food) {
        memoryCache.saveFood(food);
        fileCache.saveFood(food);
    }
}
