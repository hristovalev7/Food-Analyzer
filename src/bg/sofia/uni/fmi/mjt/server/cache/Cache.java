package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.storage.BarcodeStorage;
import bg.sofia.uni.fmi.mjt.server.cache.storage.FoodStorage;
import bg.sofia.uni.fmi.mjt.server.cache.storage.QueryStorage;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class Cache {
    public static final Path CACHE_DIRECTORY = Path.of("cache");

    private final FoodStorage foodStorage;
    private final QueryStorage queryStorage;
    private final BarcodeStorage barcodeStorage;

    public Cache(FoodStorage foodStorage, QueryStorage queryStorage, BarcodeStorage barcodeStorage) {
        this.foodStorage = foodStorage;
        this.queryStorage = queryStorage;
        this.barcodeStorage = barcodeStorage;
    }

    public void setUp() {
        foodStorage.load();
        queryStorage.load();
        barcodeStorage.load();
    }

    public void compact() {
        foodStorage.compact();
        queryStorage.compact();
        barcodeStorage.compact();
    }

    public Optional<Food> getById(int id) {
        return foodStorage.get(id);
    }

    public Optional<List<Food>> getByQuery(String query) {
        Optional<List<Integer>> fdcIdList = queryStorage.get(query);
        return fdcIdList.map(integers -> integers
            .stream()
            .map(foodStorage::get)
            .flatMap(Optional::stream)
            .toList());

    }

    public Optional<Food> getByBarcode(String barcode) {
        return barcodeStorage.get(barcode)
            .flatMap(foodStorage::get);
    }

    public void saveQuery(String query, List<Food> foodList) {
        foodList.forEach(this::saveFood);
        List<Integer> foodIds = foodList.stream()
            .map(Food::fdcId)
            .toList();
        queryStorage.put(query, foodIds);
    }

    public void saveFood(Food food) {
        foodStorage.put(food.fdcId(), food);
        if (food.gtinUpc() != null) {
            barcodeStorage.put(food.gtinUpc(), food.fdcId());
        }
    }
}
