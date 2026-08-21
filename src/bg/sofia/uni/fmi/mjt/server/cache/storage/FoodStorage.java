package bg.sofia.uni.fmi.mjt.server.cache.storage;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.entry.FoodCacheEntry;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;

public final class FoodStorage extends AbstractStorage<Integer, Food, FoodCacheEntry> {
    private static final Path CACHE_FILE = Path.of("cache", "food.txt");
    private static final Path TEMPORARY_CACHE_FILE = Path.of("cache", "food.tmp");

    private final Map<Integer, FoodCacheEntry> memoryCache;
    private final ReadWriteLock lock;
    private final Duration validityDuration;

    public FoodStorage(ReadWriteLock lock, Duration validityDuration, Gson gson, Logger logger) {
        super(gson, logger, CACHE_FILE, FoodCacheEntry.class);
        this.memoryCache = new HashMap<>();
        this.lock = lock;
        this.validityDuration = validityDuration;
    }

    @Override
    public Optional<Food> get(Integer fdcId) {
        lock.readLock().lock();
        try {
            FoodCacheEntry entry = memoryCache.get(fdcId);
            if (entry == null || entry.isExpired()) {
                return Optional.empty();
            }
            return Optional.of(entry.food());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void put(Integer foodId, Food food) {
        FoodCacheEntry foodEntry = new FoodCacheEntry(food, Instant.now().plus(validityDuration));
        lock.writeLock().lock();
        try {
            memoryCache.put(foodId, foodEntry);
            super.putInFile(foodEntry);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void load() {
        lock.writeLock().lock();
        try {
            super.load();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    protected void loadEntry(String entry) {
        try {
            FoodCacheEntry cacheEntry = super.getGson().fromJson(entry, FoodCacheEntry.class);
            if (!cacheEntry.isExpired()) {
                memoryCache.put(cacheEntry.food().fdcId(), cacheEntry);
            }
        } catch (JsonParseException e) {
            super.getLogger().logThrowable(e);
        }
    }

    public void compact() {
        lock.writeLock().lock();
        try {
            writeToTemporaryFile();
            Files.move(TEMPORARY_CACHE_FILE, CACHE_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            super.getLogger().logMessage("Couldn't compact the food cache");
            super.getLogger().logThrowable(e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void writeToTemporaryFile() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(FoodStorage.TEMPORARY_CACHE_FILE)) {
            for (var entry : memoryCache.entrySet()) {
                if (!entry.getValue().isExpired()) {
                    writer.write(super.getGson().toJson(entry.getValue()));
                    writer.newLine();
                }
            }
        }
    }
}
