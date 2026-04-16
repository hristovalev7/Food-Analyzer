package bg.sofia.uni.fmi.mjt.server.cache.entry;

public record BarcodeCacheEntry(String barcode, int fdcId) implements CacheEntry {
}
