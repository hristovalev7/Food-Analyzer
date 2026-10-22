package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CacheRequesterTest {
    private static final Food FOOD = new Food("pancake", 1, "123456789", "", List.of());
    private static final List<Food> FOOD_LIST = List.of(FOOD);
    private final Cache cache = Mockito.mock();
    private final CacheRequester cacheRequester = new CacheRequester(cache);

    @Test
    void testWhenFindByIdWhenCacheHitThenReturnsCachedFood() {
        int id = 1;
        Optional<Food> cacheHit = Optional.of(FOOD);
        when(cache.getById(id)).thenReturn(cacheHit);
        Food actual = cacheRequester.findById(id);
        assertEquals(cacheHit.get(), actual,
            "When there is food with the given id present in the cache it needs to be retrieved from the cache");
    }

    @Test
    void testWhenFindByIdWhenCacheMissThenReturnsNull() {
        int id = 1;
        when(cache.getById(id)).thenReturn(Optional.empty());
        Food actual = cacheRequester.findById(id);
        assertNull(actual, "When there is no food with the given id present in the cache null needs to be returned");
    }

    @Test
    void testWhenFindByKeywordsWhenCacheHitTheReturnsCachedList() {
        String query = "pancake";
        Optional<List<Food>> cacheHit = Optional.of(FOOD_LIST);
        when(cache.getByQuery(query)).thenReturn(cacheHit);
        List<Food> actual = cacheRequester.findByKeywords(query);
        assertEquals(cacheHit.get(), actual,
            "When there is food matching the given keywords in the cache it needs to be retrieved");
    }

    @Test
    void testWhenFindByKeywordsWhenCacheMissTheReturnsNull() {
        String query = "pancake";
        Optional<List<Food>> cacheHit = Optional.empty();
        when(cache.getByQuery(query)).thenReturn(cacheHit);
        List<Food> actual = cacheRequester.findByKeywords(query);
        assertNull(actual, "When there is no food matching the given keywords null needs ot be returned");
    }

    @Test
    void testWhenFindByBarcodeWhenCacheHitThenReturnsCachedFood() {
        String barcode = "123456789";
        Optional<Food> cacheHit = Optional.of(FOOD);
        when(cache.getByBarcode(barcode)).thenReturn(cacheHit);
        Food actual = cacheRequester.findByBarcode(barcode);
        assertEquals(cacheHit.get(), actual,
            "When there is food matching the given barcode in the cache it needs to be retrieved");
    }

    @Test
    void testWhenFindByBarcodeWhenCacheMissThenReturnsNull() {
        String barcode = "123456789";
        when(cache.getByBarcode(barcode)).thenReturn(Optional.empty());
        Food actual = cacheRequester.findByBarcode(barcode);
        assertNull(actual,
            "When there is no food matching the given barcode in the cache null needs to be returned");
    }

    @Test
    void testWhenSaveFoodCalledThenFoodSavedInCache() {
        cacheRequester.saveFood(FOOD);
        verify(cache, times(1).description(
            "When CacheRequester.saveFood() is called teh Cache.saveFood() method needs to be called once")).saveFood(
            FOOD);
    }

    @Test
    void testWhenSaveQueryCalledThenQuerySavedInCache() {
        String query = "query";
        cacheRequester.saveQuery(query, FOOD_LIST);
        verify(cache, times(1).description(
            "When CacheRequester.saveQuery() is called teh Cache.saveQuery() method needs to be called once")).saveQuery(
            query, FOOD_LIST);
    }
}
