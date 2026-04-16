package bg.sofia.uni.fmi.mjt.server.cache.entry;

import bg.sofia.uni.fmi.mjt.api.response.Food;

import java.time.Instant;

public record FoodCacheEntry(Food food, Instant expiresAt) implements CacheEntry {
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
