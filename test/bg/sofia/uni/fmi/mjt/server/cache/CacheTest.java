package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
/*
public class CacheTest {
    private final MemoryCache memoryCache = Mockito.mock();
    private final FileCache fileCache = Mockito.mock();

    private final Cache cache = new Cache(memoryCache, fileCache);

    @Test
    void testGetIDChecksMemoryCache() {
        String barcode = "barcode";
        cache.getID(barcode);
        verify(memoryCache).getIDByBarcode(barcode);
    }

    @Test
    void testGetByIdCached() {
        int id = 1;
        when(memoryCache.hasFoodWithID(id)).thenReturn(true);
        cache.getById(id);
        verify(fileCache).getFoodByID(id);
    }

    @Test
    void testGetByIdNotCached() {
        int id = 1;
        when(memoryCache.hasFoodWithID(id)).thenReturn(false);
        Food actual = cache.getById(id);
        assertNull(actual, "When the given id is not found in the cache the method should return null");
    }

    @Test
    void testGetByQueryChecksFileCache() {
        String query = "query";
        cache.getByQuery(query);
        verify(fileCache).getFoodByQuery(query);
    }

    @Test
    void testCacheQuerySavesToMemoryAndFileCache() {
        String query = "query";
        List<Food> foods = List.of();
        cache.cacheQuery(query, foods);
        verify(memoryCache).save(foods);
        verify(fileCache).save(query, foods);
    }

    @Test
    void testCacheFoodSavesToMemoryAndFileCache() {
        Food food = new Food("desec", 1, "1", "ing", List.of());
        cache.cacheFood(food);
        verify(memoryCache).saveFood(food);
        verify(fileCache).saveFood(food);
    }
}
*/