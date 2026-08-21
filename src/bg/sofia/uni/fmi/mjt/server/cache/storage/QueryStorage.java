package bg.sofia.uni.fmi.mjt.server.cache.storage;

import bg.sofia.uni.fmi.mjt.server.cache.entry.QueryCacheEntry;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;

public final class QueryStorage extends AbstractStorage<String, List<Integer>, QueryCacheEntry> {
    private static final Path CACHE_FILE = Path.of("cache", "queries.txt");
    private static final Path TEMPORARY_CACHE_FILE = Path.of("cache", "queries.tmp");

    private final Map<String, List<Integer>> memoryCache;
    private final ReadWriteLock lock;

    public QueryStorage(ReadWriteLock lock, Gson gson, Logger logger) {
        super(gson, logger, CACHE_FILE, QueryCacheEntry.class);
        this.memoryCache = new HashMap<>();
        this.lock = lock;
    }

    @Override
    public Optional<List<Integer>> get(String query) {
        lock.readLock().lock();
        try {
            List<Integer> foodList = memoryCache.get(query);
            return Optional.ofNullable(foodList);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void put(String query, List<Integer> fdcIds) {
        QueryCacheEntry cacheEntry = new QueryCacheEntry(query, fdcIds);
        lock.writeLock().lock();
        try {
            memoryCache.put(query, fdcIds);
            super.putInFile(cacheEntry);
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
            QueryCacheEntry cacheEntry = super.getGson().fromJson(entry, QueryCacheEntry.class);
            memoryCache.put(cacheEntry.query(), cacheEntry.fdcIds());
        } catch (JsonParseException e) {
            super.getLogger().logThrowable(e);
        }
    }

    public void compact() {
        lock.writeLock().lock();
        try {
            writeToTemporaryFile();
            Files.move(TEMPORARY_CACHE_FILE, CACHE_FILE, StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            super.getLogger().logMessage("Couldn't compact the query cache");
            super.getLogger().logThrowable(e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void writeToTemporaryFile() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(TEMPORARY_CACHE_FILE)) {
            for (var entry : memoryCache.entrySet()) {
                writer.write(super.getGson().toJson(new QueryCacheEntry(entry.getKey(), entry.getValue())));
                writer.newLine();
            }
        }
    }
}
