package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.CorruptedCacheException;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class MemoryCache {
    private final Logger logger;
    private final Map<String, Integer> barcodes;
    private final Set<Integer> ids;

    public MemoryCache(Logger logger, Map<String, Integer> barcodes, Set<Integer> ids) {
        this.logger = logger;
        this.barcodes = barcodes;
        this.ids = ids;
    }

    Integer getIDByBarcode(String barcode) {
        return barcodes.get(barcode);
    }

    boolean hasFoodWithID(int id) {
        return ids.contains(id);
    }

    void save(List<Food> foods) {
        for (Food food : foods) {
            saveFood(food);
        }
    }

    void saveFood(Food food) {
        if (food.gtinUpc() != null) {
            barcodes.put(food.gtinUpc(), food.fdcId());
        }
        ids.add(food.fdcId());
    }

    void addBarcodeIDPair(String barcode, String id) {
        if (id == null) {
            return;
        }
        try {
            barcodes.put(barcode, Integer.parseInt(id));
        } catch (NumberFormatException e) {
            logger.logMessage("Couldn't parse barcode: " + id);
        }
    }

    void addID(Stream<String> idStream) {
        try {
            List<Integer> idList = idStream
                .map(String::strip)
                .filter(line -> !line.isBlank())
                .map(Integer::parseInt)
                .toList();
            ids.addAll(idList);
        } catch (NumberFormatException e) {
            logger.logException(e);
            throw new CorruptedCacheException("ids.txt is corrupted", e);
        }
    }
}
