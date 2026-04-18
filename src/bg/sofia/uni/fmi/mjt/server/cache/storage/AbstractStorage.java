package bg.sofia.uni.fmi.mjt.server.cache.storage;

import bg.sofia.uni.fmi.mjt.server.cache.entry.CacheEntry;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public abstract sealed class AbstractStorage<K, V, G extends CacheEntry> implements CacheStorage<K, V>
    permits BarcodeStorage, FoodStorage, QueryStorage {
    private final Gson gson;
    private final Logger logger;
    private final Path cacheFile;
    private final Class<G> typeToken;

    protected AbstractStorage(Gson gson, Logger logger, Path cacheFile, Class<G> typeToken) {
        this.gson = gson;
        this.logger = logger;
        this.cacheFile = cacheFile;
        this.typeToken = typeToken;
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
            logger.logThrowable(e);
        }
    }

    protected void putInFile(G cacheEntry) {
        try (BufferedWriter writer = Files.newBufferedWriter(
            cacheFile, StandardOpenOption.APPEND, StandardOpenOption.CREATE)) {
            writer.write(gson.toJson(cacheEntry, typeToken));
            writer.newLine();
        } catch (IOException e) {
            logger.logThrowable(e);
        }
    }

    protected abstract void loadEntry(String entry);

    protected Gson getGson() {
        return gson;
    }

    protected Logger getLogger() {
        return logger;
    }
}
