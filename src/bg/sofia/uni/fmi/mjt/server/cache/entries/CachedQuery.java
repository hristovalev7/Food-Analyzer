package bg.sofia.uni.fmi.mjt.server.cache.entries;

import java.util.List;

public record CachedQuery(String query, List<Integer> ids) {
}
