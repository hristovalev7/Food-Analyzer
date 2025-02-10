package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class MemoryCache {
    private final Logger logger;
    private final Map<String, List<Integer>> queryResultsMap;
    private final Set<Integer> ids;
    private final Map<String, Integer> barcodeIdMap;

    public MemoryCache(Logger logger, Map<String, List<Integer>> queryResultsMap,
                       Set<Integer> ids, Map<String, Integer> barcodeIdMap) {
        this.logger = logger;
        this.queryResultsMap = queryResultsMap;
        this.ids = ids;
        this.barcodeIdMap = barcodeIdMap;
    }

    public void cache(String query, List<Food> foods) {
        List<Integer> foodIds = foods.stream()
            .map(Food::fdcId)
            .toList();
        addFoods(query, foods, foodIds);
    }

    private synchronized void addFoods(String query, List<Food> foods, List<Integer> foodIds) {
        queryResultsMap.put(query, foodIds);
        ids.addAll(foodIds);
        addBarcodes(foods);
    }

    private void addBarcodes(List<Food> foods) {
        for (Food food : foods) {
            barcodeIdMap.put(food.gtinUpc(), food.fdcId());
        }
    }

    public synchronized void cache(Food food) {
        ids.add(food.fdcId());
        barcodeIdMap.put(food.gtinUpc(), food.fdcId());
    }
}
