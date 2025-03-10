package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.CorruptedCacheException;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class FileCache {
    private static final String SUFFIX = ".txt";
    private static final Path CACHE_DIRECTORY = Path.of("cache");
    private static final Path BARCODE_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "barcodes");
    private static final Path QUERIES_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "queries");
    private static final Path FOODS_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "foods");
    private static final Path IDS_FILE = Path.of(CACHE_DIRECTORY.toString(), "ids" + SUFFIX);
    private static final Type LIST_TYPE = new TypeToken<List<Food>>() {
    }.getType();

    private final Gson gson;
    private final Logger logger;

    public FileCache(Logger logger, Gson gson) {
        this.logger = logger;
        this.gson = gson;
    }

    void createDirectories() {
        try {
            Files.createDirectories(CACHE_DIRECTORY);
            Files.createDirectories(BARCODE_DIRECTORY);
            Files.createDirectories(FOODS_DIRECTORY);
            Files.createDirectories(QUERIES_DIRECTORY);
            createIdsFile();
        } catch (IOException e) {
            logger.logException(e);
            throw new UncheckedIOException("Couldn't create the cache directory", e);
        }
    }

    private void createIdsFile() throws IOException {
        if (Files.notExists(IDS_FILE)) {
            Files.createFile(IDS_FILE);
        }
    }

    Food getFoodByID(int id) {
        Path foodFile = Path.of(FOODS_DIRECTORY.toString(), id + SUFFIX);
        Food food;
        try (BufferedReader bufferedReader = Files.newBufferedReader(foodFile)) {
            food = gson.fromJson(bufferedReader, Food.class);
        } catch (IOException e) {
            logger.logException(e);
            return null;
        }

        return food;
    }

    List<Food> getFoodByQuery(String query) {
        Path queryFile = Path.of(QUERIES_DIRECTORY.toString(), query + SUFFIX);
        if (Files.notExists(queryFile)) {
            return null;
        }

        List<Food> foods;
        try (BufferedReader queryReader = Files.newBufferedReader(queryFile)) {
            foods = gson.fromJson(queryReader, LIST_TYPE);
        } catch (IOException | JsonParseException e) {
            logger.logException(e);
            return null;
        }

        return foods;
    }

    void save(String query, List<Food> foods) {
        saveQuery(query, foods);
        for (Food food : foods) {
            saveFood(food);
        }
    }

    private void saveQuery(String query, List<Food> foods) {
        Path queryFile = Path.of(QUERIES_DIRECTORY.toString(), query + SUFFIX);

        try (BufferedWriter queryWriter = Files.newBufferedWriter(queryFile)) {
            queryWriter.write(gson.toJson(foods) + System.lineSeparator());
        } catch (IOException e) {
            logger.logException(e);
        }
    }

    void saveFood(Food food) {
        Path barcodeFile = Path.of(BARCODE_DIRECTORY.toString(), food.gtinUpc() + SUFFIX);
        Path foodFile = Path.of(FOODS_DIRECTORY.toString(), food.fdcId() + SUFFIX);

        try (BufferedWriter barcodeWriter = Files.newBufferedWriter(barcodeFile);
             BufferedWriter foodWriter = Files.newBufferedWriter(foodFile);
             BufferedWriter idWriter = Files.newBufferedWriter(IDS_FILE, StandardOpenOption.APPEND)) {

            if (food.gtinUpc() != null) {
                barcodeWriter.write(food.fdcId() + System.lineSeparator());
            }
            foodWriter.write(gson.toJson(food) + System.lineSeparator());
            idWriter.write(food.fdcId() + System.lineSeparator());

        } catch (IOException e) {
            logger.logException(e);
        }
    }

    void loadCache(MemoryCache memoryCache) {
        logger.logMessage("Loading cache...");
        if (Files.notExists(CACHE_DIRECTORY)) {
            logger.logMessage("The cache directory does not exist");
            return;
        }
        loadBarcodes(memoryCache);
        loadIds(memoryCache);
    }

    private void loadBarcodes(MemoryCache memoryCache) {
        if (Files.notExists(BARCODE_DIRECTORY)) {
            logger.logMessage("Barcode directory does not exist");
            return;
        }

        try {
            readBarcodes(memoryCache);
            logger.logMessage("Loaded barcodes");
        } catch (IOException e) {
            logger.logException(e);
            throw new CorruptedCacheException("Failed to load cache barcodes", e);
        }
    }

    private void readBarcodes(MemoryCache memoryCache) throws IOException {
        DirectoryStream<Path> barcodesDirectory = Files.newDirectoryStream(BARCODE_DIRECTORY, "*" + SUFFIX);
        for (Path path : barcodesDirectory) {
            BufferedReader barcodeFile = Files.newBufferedReader(path);
            String id = barcodeFile.readLine();
            String barcode = path.getFileName().toString().replaceAll(SUFFIX, "");
            memoryCache.addBarcodeIDPair(barcode, id);
            barcodeFile.close();
        }
    }

    private void loadIds(MemoryCache memoryCache) {
        if (Files.notExists(IDS_FILE)) {
            logger.logMessage("ids.txt does not exist");
            return;
        }

        try {
            BufferedReader idsFile = Files.newBufferedReader(IDS_FILE);
            memoryCache.addID(idsFile.lines());
            idsFile.close();
            logger.logMessage("Loaded ids");
        } catch (IOException e) {
            logger.logException(e);
            throw new CorruptedCacheException("Failed to load cache ids", e);
        }
    }
}
