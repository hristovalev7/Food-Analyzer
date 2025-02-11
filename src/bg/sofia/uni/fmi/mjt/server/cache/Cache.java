package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.CorruptedCacheException;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    private Map<String, String> queries;
    private Map<String, Integer> barcodes;
    private Set<Integer> ids;

    private final Gson gson;
    private final Logger logger;

    public synchronized List<Food> getByQuery(String query) {
        Path queryFile = Paths.get(QUERIES_DIRECTORY.toString(), query + SUFFIX);

        List<Food> foods;
        try (BufferedReader queryReader = Files.newBufferedReader(queryFile)) {
            foods = gson.fromJson(queryReader, List.class);
        } catch (IOException | JsonParseException e) {
            //TODO: log
            return null;
        }

        return foods;
    }

    public synchronized Food getByBarcode(String barcode) {
        Integer id = barcodes.get(barcode);
        if (id == null) {
            return null;
        }
        return getById(id);
    }

    public synchronized Food getById(int id) {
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
        cacheInMemory(query, foods);
        cacheInFileSystem(query, foods);
    }

    public synchronized void cache(Food food) {
        cacheFood(food);
    }

    private void cacheInMemory(String query, List<Food> foods) {
        queries.put(query, gson.toJson(foods));
        for (Food food : foods) {
            //TODO: if food isn't branded, then gtinUpc is null
            barcodes.put(food.gtinUpc(), food.fdcId());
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
        Path idFile = Paths.get(IDS_FILE.toString(), food.gtinUpc() + SUFFIX);

        try (BufferedWriter barcodeWriter = Files.newBufferedWriter(barcodeFile);
             BufferedWriter foodWriter = Files.newBufferedWriter(foodFile);
             BufferedWriter idWriter = Files.newBufferedWriter(idFile);) {

            barcodeWriter.write(food.fdcId() + System.lineSeparator());
            foodWriter.write(gson.toJson(food) + System.lineSeparator());
            idWriter.write(food.fdcId() + System.lineSeparator());

        } catch (IOException e) {
            //TODO: log
        }
    }

    public Cache(Logger logger) {
        this.gson = new GsonBuilder()
            .registerTypeAdapter(NutrientDeserializer.class, new NutrientDeserializer())
            .create();
        this.logger = logger;
        loadCache();
    }

    private void loadCache() {
        if (!Files.exists(CACHE_DIRECTORY)) {
            return;
            //TODO: log
        }

        loadQueries();
        loadBarcodes();
        loadIds();
    }

    private void loadQueries() {
        if (!Files.exists(QUERIES_DIRECTORY)) {
            //TODO: log
            return;
        }

        try {
            readQueries();
        } catch (IOException e) {
            //TODO:log
            throw new CorruptedCacheException("Failed to load cache queries", e);
        }
    }

    private void readQueries() throws IOException {
        DirectoryStream<Path> queriesDirectory = Files.newDirectoryStream(QUERIES_DIRECTORY, "*" + SUFFIX);
        for (Path path : queriesDirectory) {
            BufferedReader queryFile = Files.newBufferedReader(path);
            String line = queryFile.readLine();
            String fileName = path.getFileName().toString();
            queries.put(fileName, line);
            queryFile.close();
        }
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
            String fileName = path.getFileName().toString();
            barcodes.put(fileName, Integer.parseInt(line));
            barcodeFile.close();
        }
    }

    private void loadIds() {
        if (!Files.exists(IDS_FILE)) {
            //TODO: log
            return;
        }

        try {
            readIds();
        } catch (IOException | NumberFormatException e) {
            //TODO: log
            throw new CorruptedCacheException("Failed to load cache ids", e);
        }
    }

    private void readIds() throws IOException {
        BufferedReader idsFile = Files.newBufferedReader(IDS_FILE);
        String line = idsFile.readLine();
        Integer id = Integer.parseInt(line);
        ids.add(id);
        idsFile.close();
    }

    //TODO: Константите ще са тук
    // Ще отвори файловете
    // Ще обработи това което има
    // Ще го даде на MemoryCache
    // Ще отвори нужните writer-и
    // Ще даде writer-ите на FileCache
}
