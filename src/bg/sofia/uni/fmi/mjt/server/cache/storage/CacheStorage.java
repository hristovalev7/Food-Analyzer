package bg.sofia.uni.fmi.mjt.server.cache.storage;

import java.util.Optional;

public interface CacheStorage<K, V> {
    Optional<V> get(K key);

    void put(K key, V value);

    void load();
}
