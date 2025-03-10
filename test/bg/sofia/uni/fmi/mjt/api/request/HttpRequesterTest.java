package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class HttpRequesterTest {
    private static final String FOOD_RESPONSE =
        "{\"description\":\"description\",\"fdcId\":1,\"gtinUpc\":\"1234567890\",\"foodNutrients\":[]}";
    private static final String RESPONSE =
        "{\"currentPage\":1,\"totalPages\":1,\"foods\":[" + FOOD_RESPONSE + "]}";
    private static final Food FOOD = new Food("description", 1, "1234567890", null, List.of());
    private final HttpResponse<String> httpResponse = Mockito.mock();
    private final HttpClient httpClient = Mockito.mock();
    private final Cache cache = Mockito.mock();
    private final Logger logger = Mockito.mock();

    private final HttpRequester requester = new HttpRequester("API_KEY", httpClient, cache, logger);

    @Test
    void testFindByIdNotCached() throws IOException, InterruptedException {
        int id = 1;
        when(cache.getById(id)).thenReturn(null);
        doNothing().when(logger).logMessage(anyString());
        doNothing().when(cache).cacheFood(any());
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn(FOOD_RESPONSE);
        Food actual = requester.findById(id);
        verify(httpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        assertEquals(FOOD, actual, "When an id is not cached, the server needs to make a request");
    }

    @Test
    void testFindByIdCached() {
        int id = 1;
        when(cache.getById(id)).thenReturn(FOOD);
        Food actual = requester.findById(id);
        verify(cache).getById(id);
        assertEquals(FOOD, actual, "When the id is cached, the server needs to return the entry in the cache");
    }

    @Test
    void testFindByBarcodeNotCached() {
        String barcode = "barcode";
        when(cache.getID(barcode)).thenReturn(null);
        Food actual = requester.findByBarcode(barcode);
        assertNull(actual, "When the barcode is not cached, the server needs to return null");
    }

    @Test
    void testFindByKeywordsNotCached() throws IOException, InterruptedException {
        String keywords = "raffaello treat";
        when(cache.getByQuery(keywords)).thenReturn(null);
        doNothing().when(logger).logMessage(anyString());
        doNothing().when(cache).cacheFood(any());
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn(RESPONSE);
        List<Food> actual = requester.findByKeywords(keywords);
        verify(httpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        assertEquals(List.of(FOOD), actual, "When the user query is not cached the server needs to make a request");
    }

    @Test
    void testFindByKeywordsWhenIOExceptionThrownLogs() throws IOException, InterruptedException {
        String keywords = "raffaello treat";
        when(cache.getByQuery(keywords)).thenReturn(null);
        doNothing().when(logger).logMessage(anyString());
        doNothing().when(cache).cacheFood(any());
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(IOException.class);
        requester.findByKeywords(keywords);
        verify(logger).logException(any(IOException.class));
    }

    @Test
    void testFindByKeywordsWhenInterruptedExceptionThrownLogs() throws IOException, InterruptedException {
        String keywords = "raffaello treat";
        when(cache.getByQuery(keywords)).thenReturn(null);
        doNothing().when(logger).logMessage(anyString());
        doNothing().when(cache).cacheFood(any());
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(
            InterruptedException.class);
        requester.findByKeywords(keywords);
        verify(logger).logException(any(InterruptedException.class));
    }
}
