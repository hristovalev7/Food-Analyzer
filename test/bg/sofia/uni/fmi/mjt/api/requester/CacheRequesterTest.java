package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

public class CacheRequesterTest {
    private static final Food CACHE_HIT_FOOD = new Food("pancake", 1, "123456789", "", List.of());
    private static final List<Food> CACHE_HIT_LIST = List.of(CACHE_HIT_FOOD);
    private final Cache cache = Mockito.mock();
    private final CacheRequester cacheRequester = new CacheRequester(cache);

    @Test
    void testFindByIdWhenCacheHitThenReturnsCachedFood() {
        int id = 1;
        Optional<Food> expected = Optional.of(CACHE_HIT_FOOD);
        when(cache.getById(id)).thenReturn(expected);
        Food actual = cacheRequester.findById(id);
        assertEquals(expected.get(), actual,
            "When there is food with the given id present in the cache it needs to be retrieved from the cache");
    }

    @Test
    void testFindByIdWhenCacheMissThenReturnsNull() {
        int id = 1;
        when(cache.getById(id)).thenReturn(Optional.empty());
        Food actual = cacheRequester.findById(id);
        assertNull(actual, "When there is no food with the given id present in the cache null needs to be returned");
    }

    @Test
    void testFindByKeywordsWhenCacheHitTheReturnsCachedList() {
        String query = "pancake";
        Optional<List<Food>> expected = Optional.of(CACHE_HIT_LIST);
        when(cache.getByQuery(query)).thenReturn(expected);
        List<Food> actual = cacheRequester.findByKeywords(query);
        assertEquals(expected.get(), actual,
            "When there is food matching the given keywords in the cache it needs to be retrieved");
    }

    @Test
    void testFindByKeywordsWhenCacheMissTheReturnsNull() {
        String query = "pancake";
        Optional<List<Food>> expected = Optional.empty();
        when(cache.getByQuery(query)).thenReturn(expected);
        List<Food> actual = cacheRequester.findByKeywords(query);
        assertNull(actual, "When there is food matching the given keywords in the cache it needs to be retrieved");
    }

}
