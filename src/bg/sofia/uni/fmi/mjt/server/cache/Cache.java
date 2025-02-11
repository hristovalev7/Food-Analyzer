package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.exception.CorruptedCacheException;
import bg.sofia.uni.fmi.mjt.server.cache.entries.CachedBarcode;
import bg.sofia.uni.fmi.mjt.server.cache.entries.CachedQuery;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Cache {
    private static final String SUFFIX = ".txt";
    private static final Path CACHE_DIRECTORY = Path.of("cache");
    private static final Path IDS_FILE = Path.of(CACHE_DIRECTORY.toString(), "ids" + SUFFIX);
    private static final Path BARCODES_FILE = Path.of(CACHE_DIRECTORY.toString(), "barcodes" + SUFFIX);
    private static final Path QUERIES_FILE = Path.of(CACHE_DIRECTORY.toString(), "queries" + SUFFIX);
    private static final Path FOOD_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "food");

    private Map<String, List<Integer>> queries;
    private Map<String, Integer> barcodes;
    private Set<Integer> ids;
    private final Logger logger;
    private FileCache fileCache;
    private final Gson gson;
//    private final MemoryCache memoryCache;

    public Cache(Logger logger) {
        this.logger = logger;
        gson = new Gson();
        fileCache = new FileCache(logger);
//        memoryCache = new MemoryCache(logger);
    }

    private void loadCache() {
        if (Files.notExists(CACHE_DIRECTORY)) {
            return;
        }
    }

    private void readCache() {
        List<CachedBarcode> cachedBarcodes;
        List<CachedQuery> cachedQueries;

        try (BufferedReader barcodesReader = Files.newBufferedReader(BARCODES_FILE);
             BufferedReader queriesReader = Files.newBufferedReader(QUERIES_FILE)) {

            cachedBarcodes = gson.fromJson(barcodesReader, List.class);
            cachedQueries = gson.fromJson(queriesReader, List.class);
        } catch (IOException | JsonIOException | JsonSyntaxException e) {
            //TODO: throw Corrupted cache exception??
            logger.log(e);
            throw new CorruptedCacheException("The cache is corrupted", e);
        }

        setQueries(cachedQueries);
        setBarcodes(cachedBarcodes);
    }

    private void setQueries(List<CachedQuery> cachedQueries) {
        queries = cachedQueries.stream()
            .collect(Collectors.toMap(
                CachedQuery::query,
                CachedQuery::ids
            ));
    }

    private void setBarcodes(List<CachedBarcode> cachedBarcodes) {
        barcodes = cachedBarcodes.stream()
            .collect(Collectors.toMap(
                CachedBarcode::barcode,
                CachedBarcode::id
            ));
    }

    //TODO: Константите ще са тук
    // Ще отвори файловете
    // Ще обработи това което има
    // Ще го даде на MemoryCache
    // Ще отвори нужните writer-и
    // Ще даде writer-ите на FileCache
}
