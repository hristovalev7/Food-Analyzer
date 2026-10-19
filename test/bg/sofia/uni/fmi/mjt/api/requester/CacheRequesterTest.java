package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CacheRequesterTest {
    private static final Food CACHE_HIT_FOOD = new Food("pancake", 1, "123456789", "", List.of());
    private final Cache cache = Mockito.mock();
    private final CacheRequester cacheRequester = new CacheRequester(cache);

    @Test
    void testWhenCacheHitThenReturnsCachedFood() {
        int id = 1;
        Optional<Food> expected = Optional.of(CACHE_HIT_FOOD);
        when(cache.getById(id)).thenReturn(expected);
        Food actual = cacheRequester.findById(id);
        verify(cache).getById(id);
        assertEquals(expected.get(), actual);
    }

    @Test
    void testWhenCacheMissThenReturnsNull() {
        int id = 1;
        when(cache.getById(id)).thenReturn(Optional.empty());
        Food actual = cacheRequester.findById(id);
        assertNull(actual);
    }
}
