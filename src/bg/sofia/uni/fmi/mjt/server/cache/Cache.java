package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;

import java.util.List;

public class Cache {
    private final MemoryCache memoryCache;
    private final FileCache fileCache;

    public Cache(MemoryCache memoryCache, FileCache fileCache) {
        this.memoryCache = memoryCache;
        this.fileCache = fileCache;
    }

    public void setUp() {
        fileCache.createDirectories();
        fileCache.loadCache(memoryCache);
    }

    public synchronized Integer getID(String barcode) {
        return memoryCache.getIDByBarcode(barcode);
    }

    public synchronized Food getById(int id) {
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
