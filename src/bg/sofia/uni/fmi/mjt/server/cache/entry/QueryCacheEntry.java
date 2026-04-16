package bg.sofia.uni.fmi.mjt.server.cache.entry;

import java.util.List;

public record QueryCacheEntry(String query, List<Integer> fdcIds) implements CacheEntry {
}
