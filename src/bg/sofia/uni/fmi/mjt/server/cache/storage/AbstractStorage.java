package bg.sofia.uni.fmi.mjt.server.cache.storage;

import bg.sofia.uni.fmi.mjt.server.cache.entry.CacheEntry;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public abstract sealed class AbstractStorage<K, V> implements CacheStorage<K, V>
    permits BarcodeStorage, FoodStorage, QueryStorage {
    private final Gson gson;
    private final Path cacheFile;

    protected AbstractStorage(Gson gson, Path cacheFile) {
        this.gson = gson;
        this.cacheFile = cacheFile;
    }

    @Override
    public void load() {
        if (Files.notExists(cacheFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(cacheFile)) {
            reader.lines()
                .filter(line -> !line.isBlank())
                .forEach(this::loadEntry);
        } catch (IOException e) {
            // log
            e.printStackTrace();
        }
    }

    protected void putInFile(CacheEntry cacheEntry) {
        try (BufferedWriter writer = Files.newBufferedWriter(
            cacheFile, StandardOpenOption.APPEND, StandardOpenOption.CREATE)) {
            writer.write(gson.toJson(cacheEntry));
            writer.newLine();
        } catch (IOException e) {
            // log
            e.printStackTrace();
        }
    }

    protected abstract void loadEntry(String entry);

    protected Gson getGson() {
        return gson;
    }
}
