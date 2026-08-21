package bg.sofia.uni.fmi.mjt.server.cache.storage;

import bg.sofia.uni.fmi.mjt.server.cache.entry.BarcodeCacheEntry;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;

public final class BarcodeStorage extends AbstractStorage<String, Integer, BarcodeCacheEntry> {
    private static final Path CACHE_FILE = Path.of("cache", "barcodes.txt");
    private static final Path TEMPORARY_CACHE_FILE = Path.of("cache", "barcodes.tmp");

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

    public void compact() {
        lock.writeLock().lock();
        try {
            writeToTemporaryFile();
            Files.move(TEMPORARY_CACHE_FILE, CACHE_FILE, StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            super.getLogger().logMessage("Couldn't compact the barcode cache");
            super.getLogger().logThrowable(e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void writeToTemporaryFile() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(TEMPORARY_CACHE_FILE)) {
            for (var entry : memoryCache.entrySet()) {
                writer.write(super.getGson().toJson(new BarcodeCacheEntry(entry.getKey(), entry.getValue())));
                writer.newLine();
            }
        }
    }
}
