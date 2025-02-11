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
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Cache {
    private static final String SUFFIX = ".txt";
    private static final Path CACHE_DIRECTORY = Path.of("cache");
    private static final Path BARCODE_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "barcodes");
    private static final Path QUERIES_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "queries");
    private static final Path FOODS_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "foods");
    private static final Path IDS_FILE = Path.of(CACHE_DIRECTORY.toString(), "ids" + SUFFIX);

    // Черна магия от Troubleshooting Guide-а в GitHub repo-то на gson
    private static final Type LIST_TYPE = new TypeToken<List<Food>>() {
    }.getType();

    private Map<String, Integer> barcodes;
    private Set<Integer> ids;

    private final Gson gson;
    private final Logger logger;

    public synchronized Integer getID(String barcode) {
        return barcodes.get(barcode);
    }

    public synchronized List<Food> getByQuery(String query) {
        Path queryFile = Paths.get(QUERIES_DIRECTORY.toString(), query + SUFFIX);

        List<Food> foods;
        try (BufferedReader queryReader = Files.newBufferedReader(queryFile)) {
            foods = gson.fromJson(queryReader, LIST_TYPE);
        } catch (IOException | JsonParseException e) {
            //TODO: log
            return null;
        }

        return foods;
    }

    public synchronized Food getByBarcode(String barcode) {
        Integer id = barcodes.get(barcode);
        return getById(id);
    }

    public synchronized Food getById(int id) {
        if (!ids.contains(id)) {
            return null;
        }

        Path foodFile = Paths.get(FOODS_DIRECTORY.toString(), id + SUFFIX);

        Food food;
        try (BufferedReader bufferedReader = Files.newBufferedReader(foodFile)) {
            food = gson.fromJson(bufferedReader, Food.class);
        } catch (IOException e) {
            //TODO: log
            return null;
        }

        return food;
    }

    public synchronized void cache(String query, List<Food> foods) {
        if (query == null || foods == null) {
            return;
        }
        cacheInMemory(foods);
        cacheInFileSystem(query, foods);
    }

    public synchronized void cache(Food food) {
        if (food == null) {
            return;
        }
        cacheFood(food);
    }

    private void cacheInMemory(List<Food> foods) {
        for (Food food : foods) {
            if (food.gtinUpc() != null) {
                barcodes.put(food.gtinUpc(), food.fdcId());
            }
            ids.add(food.fdcId());
        }
    }

    private void cacheInFileSystem(String query, List<Food> foods) {
        cacheQuery(query, foods);
        for (Food food : foods) {
            cacheFood(food);
        }
    }

    private void cacheQuery(String query, List<Food> foods) {
        Path queryFile = Paths.get(QUERIES_DIRECTORY.toString(), query + SUFFIX);

        try (BufferedWriter queryWriter = Files.newBufferedWriter(queryFile)) {
            queryWriter.write(gson.toJson(foods) + System.lineSeparator());
        } catch (IOException e) {
            //TODO: log
        }
    }

    private void cacheFood(Food food) {
        Path barcodeFile = Paths.get(BARCODE_DIRECTORY.toString(), food.gtinUpc() + SUFFIX);
        Path foodFile = Paths.get(FOODS_DIRECTORY.toString(), food.fdcId() + SUFFIX);

        try (BufferedWriter barcodeWriter = Files.newBufferedWriter(barcodeFile);
             BufferedWriter foodWriter = Files.newBufferedWriter(foodFile);
             BufferedWriter idWriter = Files.newBufferedWriter(IDS_FILE, StandardOpenOption.APPEND)) {

            if (food.gtinUpc() != null) {
                barcodeWriter.write(food.fdcId() + System.lineSeparator());
            }
            foodWriter.write(gson.toJson(food) + System.lineSeparator());
            idWriter.write(food.fdcId() + System.lineSeparator());

        } catch (IOException e) {
            //TODO: log
        }
    }

    public Cache(Logger logger) {
        this.gson = new Gson();
        this.logger = logger;
        loadCache();
        createDirectories();
        System.out.println("DELETEME");
    }

    private void createDirectories() {
        try {
            Files.createDirectories(CACHE_DIRECTORY);
            Files.createDirectories(BARCODE_DIRECTORY);
            Files.createDirectories(FOODS_DIRECTORY);
            Files.createDirectories(QUERIES_DIRECTORY);
            if (Files.notExists(IDS_FILE)) {
                Files.createFile(IDS_FILE);
            }
        } catch (IOException e) {
            //TODO: log
            throw new UncheckedIOException("Couldn't create the cache directory", e);
        }
    }

    private void loadCache() {
        barcodes = new HashMap<>();
        ids = new HashSet<>();
        if (!Files.exists(CACHE_DIRECTORY)) {
            return;
            //TODO: log
        }
        loadBarcodes();
        loadIds();
    }

    private void loadBarcodes() {
        if (!Files.exists(BARCODE_DIRECTORY)) {
            return;
            //TODO:log
        }

        try {
            readBarcodes();
        } catch (IOException e) {
            //TODO:log
            throw new CorruptedCacheException("Failed to load cache barcodes", e);
        }
    }

    private void readBarcodes() throws IOException {
        DirectoryStream<Path> barcodesDirectory = Files.newDirectoryStream(BARCODE_DIRECTORY, "*" + SUFFIX);
        for (Path path : barcodesDirectory) {
            BufferedReader barcodeFile = Files.newBufferedReader(path);
            String line = barcodeFile.readLine();
            String fileName = path.getFileName().toString().replaceAll(SUFFIX, "");
            if (line != null) {
                barcodes.put(fileName, Integer.parseInt(line));
            }
            barcodeFile.close();
        }
    }

    private void loadIds() {
        if (!Files.exists(IDS_FILE)) {
            //TODO: logs
            logger.log("ids.txt not found");
            return;
        }

        try {
            readIds();
        } catch (IOException | NumberFormatException e) {
            //TODO: logs
            logger.log(e);
            throw new CorruptedCacheException("Failed to load cache ids", e);
        }
    }

    private void readIds() throws IOException {
        BufferedReader idsFile = Files.newBufferedReader(IDS_FILE);
        List<Integer> idList = idsFile.lines().map(Integer::parseInt).toList();
        ids.addAll(idList);
        idsFile.close();
    }
}
