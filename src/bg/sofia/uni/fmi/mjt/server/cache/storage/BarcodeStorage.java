package bg.sofia.uni.fmi.mjt.server.cache.storage;

import bg.sofia.uni.fmi.mjt.server.cache.entry.BarcodeCacheEntry;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;

public final class BarcodeStorage extends AbstractStorage<String, Integer, BarcodeCacheEntry> {
    private static final Path CACHE_FILE = Path.of("cache", "barcodes.txt");

    private final Map<String, Integer> memoryCache;
    private final ReadWriteLock lock;

    public BarcodeStorage(ReadWriteLock lock, Gson gson, Logger logger) {
        super(gson, logger, CACHE_FILE, BarcodeCacheEntry.class);
        this.memoryCache = new HashMap<>();
        this.lock = lock;
    }

    @Override
    public Optional<Integer> get(String barcode) {
        lock.readLock().lock();
        try {
            Integer fdcId = memoryCache.get(barcode);
            return Optional.ofNullable(fdcId);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void put(String barcode, Integer foodId) {
        BarcodeCacheEntry entry = new BarcodeCacheEntry(barcode, foodId);
        lock.writeLock().lock();
        try {
            memoryCache.put(barcode, foodId);
            super.putInFile(entry);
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
            BarcodeCacheEntry barcodeCacheEntry = super.getGson().fromJson(entry, BarcodeCacheEntry.class);
            memoryCache.put(barcodeCacheEntry.barcode(), barcodeCacheEntry.fdcId());
        } catch (JsonParseException e) {
            super.getLogger().logThrowable(e);
        }
    }
}
