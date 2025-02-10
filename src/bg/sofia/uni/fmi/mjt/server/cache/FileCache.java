package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class FileCache {
    private static final String SUFFIX = ".txt";
    private static final Path CACHE_DIRECTORY = Path.of("cache");
    private static final Path IDS_FILE = Path.of(CACHE_DIRECTORY.toString(), "ids" + SUFFIX);
    private static final Path BARCODES_FILE = Path.of(CACHE_DIRECTORY.toString(), "barcodes" + SUFFIX);
    private static final Path QUERIES_FILE = Path.of(CACHE_DIRECTORY.toString(), "queries" + SUFFIX);
    private static final Path FOOD_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "food");

    private final Logger logger;
    private final BufferedWriter idWriter;
    private final BufferedWriter barcodeWriter;
    private final BufferedWriter queriesWriter;

    public FileCache(Logger logger) {
        this.logger = logger;
        createDirectories();

        try {
            idWriter = Files.newBufferedWriter(IDS_FILE, StandardOpenOption.APPEND);
            barcodeWriter = Files.newBufferedWriter(BARCODES_FILE, StandardOpenOption.APPEND);
            queriesWriter = Files.newBufferedWriter(QUERIES_FILE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            logger.log(e);
            throw new UncheckedIOException("Couldn't open the cache files", e);
        }
    }

    private void createDirectories() {
        try {
            Files.createDirectories(CACHE_DIRECTORY);
            Files.createDirectories(FOOD_DIRECTORY);
        } catch (IOException e) {
            logger.log(e);
        }
    }

    public synchronized void cache(String query, List<Food> foods, List<Integer> ids) {
        try {
            cacheQuery(query, ids);
            cacheBarcodes(foods);
            cacheIds(ids);
            cacheFoods(foods);
        } catch (IOException e) {
            logger.log(e);
        }
    }

    private void cacheQuery(String query, List<Integer> ids) throws IOException {
        if (queriesWriter == null) {
            return;
        }

        queriesWriter.write(query);
        queriesWriter.write('\0');
        for (Integer id : ids) {
            queriesWriter.write(id);
            queriesWriter.write(',');
        }
    }

    private void cacheBarcodes(List<Food> foods) throws IOException {
        if (barcodeWriter == null) {
            return;
        }

        for (Food food : foods) {
            barcodeWriter.write(food.gtinUpc() + ' ' + food.fdcId());
            barcodeWriter.newLine();
        }
    }

    private void cacheIds(List<Integer> ids) throws IOException {
        if (idWriter == null) {
            return;
        }

        for (Integer id : ids) {
            idWriter.write(id);
            idWriter.newLine();
        }
    }

    private void cacheFoods(List<Food> foods) throws IOException {
        for (Food food : foods) {
            Path path = Path.of(FOOD_DIRECTORY.toString(), food.fdcId() + SUFFIX);
            BufferedWriter writer = Files.newBufferedWriter(path);
            Gson gson = new Gson();
            writer.write(gson.toJson(food));
            writer.newLine();
            writer.close();
        }
    }
}
