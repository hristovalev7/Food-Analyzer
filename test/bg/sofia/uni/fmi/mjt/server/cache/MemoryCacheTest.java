package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.CorruptedCacheException;
import bg.sofia.uni.fmi.mjt.server.logger.LoggerOLD;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

public class MemoryCacheTest {
    private static final Food FOOD = new Food("", 1, "123", "", List.of());
    private static final Food FOOD_NO_GTIN = new Food("", 2, null, "", List.of());
    private final LoggerOLD loggerOLD = Mockito.mock();
    private final Set<Integer> ids = new HashSet<>();
    private final Map<String, Integer> barcodes = new HashMap<>();
    private final MemoryCache memoryCache = new MemoryCache(loggerOLD, barcodes, ids);

    @BeforeEach
    void setUp() {
        ids.clear();
        barcodes.clear();
    }

    @Test
    void testSaveFoodWithGtin() {
        String gtin = FOOD.gtinUpc();
        int id = FOOD.fdcId();
        memoryCache.saveFood(FOOD);
        assertTrue(ids.contains(id), "After saving a food item, the id needs to be added in the set");
        assertTrue(barcodes.containsKey(gtin),
            "After saving a food item with a gtinUpc, the gtinUpc needs to be added in the map");
    }

    @Test
    void testSaveFoodWithoutGtin() {
        String gtin = FOOD_NO_GTIN.gtinUpc();
        int id = FOOD_NO_GTIN.fdcId();
        memoryCache.saveFood(FOOD_NO_GTIN);
        assertTrue(ids.contains(id), "After saving a food item, the id needs to be added in the set");
        assertFalse(barcodes.containsKey(gtin),
            "After saving a food item without a gtinUpc, the gtinUpc shouldn't be added in the map");
    }

    @Test
    void testSaveListOfFoods() {
        List<Food> foods = List.of(FOOD, FOOD_NO_GTIN);
        memoryCache.save(foods);
        assertTrue(barcodes.containsKey(FOOD.gtinUpc()),
            "After saving a list of foods the gtin of the food with a gtin should be added to the map");
        assertFalse(barcodes.containsKey(FOOD_NO_GTIN.gtinUpc()),
            "After saving a list of foods the gtin of the food without a gtin shouldn't be added to the map");
        assertTrue(ids.contains(FOOD.fdcId()),
            "After saving a list of foods the id of the food with a gtin should be added to the set");
        assertTrue(ids.contains(FOOD_NO_GTIN.fdcId()),
            "After saving a list of foods the id of the food without a gtin should be added to the set");
    }

    @Test
    void testAddBarcodeIDPairValid() {
        String barcode = "barcode";
        String id = "1";
        memoryCache.addBarcodeIDPair(barcode, id);
        assertTrue(barcodes.containsKey(barcode), "Trying to add a valid barcode-ID pair should add it to the map");
    }

    @Test
    void testAddBarcodeIDPariInvalidID() {
        String barcode = "barcode";
        String id = "abc";
        memoryCache.addBarcodeIDPair(barcode, id);
        verify(loggerOLD).logMessage(anyString());
        assertFalse(barcodes.containsKey(barcode),
            "Trying to add a barcode-id pair with invalid id shouldn't add it to the map");
    }

    @Test
    void testAddBarcodeIDPariNullID() {
        String barcode = "barcode";
        memoryCache.addBarcodeIDPair(barcode, null);
        assertFalse(barcodes.containsKey(barcode),
            "Trying to add a barcode-id pair with a null id shouldn't add it to the map");
    }

    @Test
    void testAddIDValid() {
        List<Integer> expectedIDs = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
        Stream<String> idStream = Stream.of("1", "2", "3", "4", "5", "6", "7", "8", "9");
        memoryCache.addID(idStream);
        assertTrue(ids.containsAll(expectedIDs), "Trying to add many valid ids should add them to the set");
    }

    @Test
    void testAddIDInvalid() {
        Stream<String> idStream = Stream.of("1", "2", "3", "abc", "5", "6", "7", "8", "9");
        assertThrows(CorruptedCacheException.class, () -> memoryCache.addID(idStream),
            "CorruptedCacheException should be thrown when there is an invalid id in ids.txt");
        verify(loggerOLD).logException(any());
    }
}
