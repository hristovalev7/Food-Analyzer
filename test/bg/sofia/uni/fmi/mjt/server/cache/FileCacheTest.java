package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.logger.LoggerOLD;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class FileCacheTest {
    private static final String SUFFIX = ".txt";
    private static final Path CACHE_DIRECTORY = Path.of("cache");
    private static final Path BARCODE_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "barcodes");
    private static final Path QUERIES_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "queries");
    private static final Path FOODS_DIRECTORY = Path.of(CACHE_DIRECTORY.toString(), "foods");
    private static final Path IDS_FILE = Path.of(CACHE_DIRECTORY.toString(), "ids" + SUFFIX);
    private static final Type LIST_TYPE = new TypeToken<List<Food>>() {
    }.getType();

    private final LoggerOLD loggerOLD = Mockito.mock();
    private final Gson gson = Mockito.mock();
    private final FileCache fileCache = new FileCache(loggerOLD, gson);

    @Test
    void testGetFoodByIDValidID() throws IOException {
        BufferedReader reader = Mockito.mock();
        doNothing().when(reader).close();
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedReader(any())).thenReturn(reader);
            fileCache.getFoodByID(1);
            verify(gson).fromJson(reader, Food.class);
        }
    }

    @Test
    void testGetFoodByIDInvalidID() {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedReader(any())).thenThrow(IOException.class);
            Food result = fileCache.getFoodByID(1);
            verify(loggerOLD).logException(any(IOException.class));
            assertNull(result, "Null should be returned when an invalid id is given");
        }
    }

    @Test
    void testGetFoodByQueryValidQuery() throws IOException {
        BufferedReader reader = Mockito.mock();
        doNothing().when(reader).close();
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedReader(any())).thenReturn(reader);
            fileCache.getFoodByQuery("query");
            verify(gson).fromJson(reader, LIST_TYPE);
        }
    }

    @Test
    void testGetFoodByQueryNotCached() {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.notExists(any())).thenReturn(true);
            List<Food> result = fileCache.getFoodByQuery("query");
            assertNull(result, "Null should be returned when trying to get a query that is not in the cache");
        }
    }

    @Test
    void testGetFoodByQueryIOException() {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedReader(any())).thenThrow(IOException.class);
            List<Food> result = fileCache.getFoodByQuery("query");
            verify(loggerOLD).logException(any(IOException.class));
            assertNull(result, "Null should be returned when opening the file with the food data throws IOException");
        }
    }

    @Test
    void testSaveFood() throws IOException {
        BufferedWriter barcodeWriter = Mockito.mock();
        BufferedWriter foodWriter = Mockito.mock();
        BufferedWriter idWriter = Mockito.mock();
        doNothing().when(foodWriter).write(anyString());
        doNothing().when(barcodeWriter).write(anyString());
        doNothing().when(idWriter).write(anyString());

        Food food = new Food("", 1, "1", "", List.of());
        Path barcodeFile = Path.of(BARCODE_DIRECTORY.toString(), food.gtinUpc() + SUFFIX);
        Path foodFile = Path.of(FOODS_DIRECTORY.toString(), food.fdcId() + SUFFIX);
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedWriter(barcodeFile)).thenReturn(barcodeWriter);
            mockedFiles.when(() -> Files.newBufferedWriter(foodFile)).thenReturn(foodWriter);
            mockedFiles.when(() -> Files.newBufferedWriter(IDS_FILE, StandardOpenOption.APPEND)).thenReturn(idWriter);

            fileCache.saveFood(food);

            verify(barcodeWriter).write(food.fdcId() + System.lineSeparator());
            verify(foodWriter).write(gson.toJson(food) + System.lineSeparator());
            verify(idWriter).write(food.fdcId() + System.lineSeparator());
        }
    }

    @Test
    void testSaveFoodNullGtin() throws IOException {
        BufferedWriter barcodeWriter = Mockito.mock();
        BufferedWriter foodWriter = Mockito.mock();
        BufferedWriter idWriter = Mockito.mock();
        doNothing().when(foodWriter).write(anyString());
        doNothing().when(barcodeWriter).write(anyString());
        doNothing().when(idWriter).write(anyString());

        Food food = new Food("", 1, null, "", List.of());
        Path barcodeFile = Path.of(BARCODE_DIRECTORY.toString(), food.gtinUpc() + SUFFIX);
        Path foodFile = Path.of(FOODS_DIRECTORY.toString(), food.fdcId() + SUFFIX);
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedWriter(barcodeFile)).thenReturn(barcodeWriter);
            mockedFiles.when(() -> Files.newBufferedWriter(foodFile)).thenReturn(foodWriter);
            mockedFiles.when(() -> Files.newBufferedWriter(IDS_FILE, StandardOpenOption.APPEND)).thenReturn(idWriter);

            fileCache.saveFood(food);

            verify(barcodeWriter, never()).write(food.fdcId() + System.lineSeparator());
            verify(foodWriter).write(gson.toJson(food) + System.lineSeparator());
            verify(idWriter).write(food.fdcId() + System.lineSeparator());
        }
    }

    @Test
    void testSaveFoodIOExceptionThrown() throws IOException {
        BufferedWriter barcodeWriter = Mockito.mock();
        BufferedWriter foodWriter = Mockito.mock();
        BufferedWriter idWriter = Mockito.mock();

        Food food = new Food("", 1, "1", "", List.of());
        Path barcodeFile = Path.of(BARCODE_DIRECTORY.toString(), food.gtinUpc() + SUFFIX);
        Path foodFile = Path.of(FOODS_DIRECTORY.toString(), food.fdcId() + SUFFIX);
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newBufferedWriter(barcodeFile)).thenThrow(IOException.class);
            mockedFiles.when(() -> Files.newBufferedWriter(foodFile)).thenReturn(foodWriter);
            mockedFiles.when(() -> Files.newBufferedWriter(IDS_FILE, StandardOpenOption.APPEND)).thenReturn(idWriter);

            fileCache.saveFood(food);

            verify(barcodeWriter, never()).write(food.fdcId() + System.lineSeparator());
            verify(foodWriter, never()).write(gson.toJson(food) + System.lineSeparator());
            verify(idWriter, never()).write(food.fdcId() + System.lineSeparator());
            verify(loggerOLD).logException(any(IOException.class));
        }
    }

    @Test
    void testLoadCacheDirectoryAllExist() throws IOException {
        Path path = Mockito.mock();
        DirectoryStream<Path> barcodesDirectory = Mockito.mock();
        BufferedReader barcodeFile = Mockito.mock();
        BufferedReader idFile = Mockito.mock();
        Iterator<Path> iterator = List.of(path).iterator();
        when(barcodesDirectory.iterator()).thenReturn(iterator);
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newDirectoryStream(BARCODE_DIRECTORY, "*" + SUFFIX))
                .thenReturn(barcodesDirectory);
            mockedFiles.when(() -> Files.newBufferedReader(path)).thenReturn(barcodeFile);
            mockedFiles.when(() -> Files.newBufferedReader(IDS_FILE)).thenReturn(idFile);
            when(barcodeFile.readLine()).thenReturn("barcode");
            Stream<String> lines = Stream.of("line1");
            when(idFile.lines()).thenReturn(lines);
            when(path.getFileName()).thenReturn(path);
            MemoryCache memoryCache = Mockito.mock();
            doNothing().when(memoryCache).addBarcodeIDPair(anyString(), anyString());
            doNothing().when(barcodeFile).close();
            doNothing().when(memoryCache).addID(lines);

            fileCache.loadCache(memoryCache);

            verify(memoryCache).addBarcodeIDPair(anyString(), anyString());
        }
    }

}
