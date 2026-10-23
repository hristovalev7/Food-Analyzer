package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.request.Query;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.description;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class HttpRequesterTest {
    private static final Character QUERY_DELIMITER = '?';
    private static final String SCHEME = "https://";
    private static final String HOST = "api.nal.usda.gov/fdc";
    private static final String KEYWORDS_ENDPOINT = "/v1/foods/search";
    private static final String ID_ENDPOINT = "/v1/food/";
    private static final String KEYWORDS_URL = SCHEME + HOST + KEYWORDS_ENDPOINT + QUERY_DELIMITER;
    private static final String ID_URL = SCHEME + HOST + ID_ENDPOINT;
    private static final int MAX_PAGE_SIZE = 5;

    private static final int ID = 1;

    private final ApiKey apiKey = ApiKey.from("API_KEY");
    private final HttpClient httpClient = Mockito.mock();
    private final Gson gson = new GsonBuilder()
        .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
        .create();
    private final Logger logger = Mockito.mock();
    private final HttpRequester httpRequester = new HttpRequester(apiKey, httpClient, gson, logger);

    @Test
    void testWhenFindByIdCalledThenCorrectEndpointIsQueried() throws IOException, InterruptedException {
        String expectedUriString = ID_URL + ID + QUERY_DELIMITER + Query.from(apiKey, List.of());
        URI expectedUri = URI.create(expectedUriString);
        HttpRequest expectedRequest = HttpRequest.newBuilder(expectedUri).build();
        httpRequester.findById(ID);
        verify(httpClient, description("When findByIdIsCalled it needs toq query " + expectedUriString)).send(
            eq(expectedRequest), any());
    }

    @Test
    void testWhenFindByIdFailsBecauseOfIOExceptionThenLogged() throws IOException, InterruptedException {
        when(httpClient.send(any(), any())).thenThrow(IOException.class);
        httpRequester.findById(ID);
        verify(logger, description("When an IOException occurs it needs to be logged")).logThrowable(
            any(IOException.class));
    }

    @Test
    void testWhenFindByIdFailsBecauseOfInterruptedExceptionThenLogged() throws IOException, InterruptedException {
        when(httpClient.send(any(), any())).thenThrow(InterruptedException.class);
        httpRequester.findById(ID);
        verify(logger, description("When an InterruptedException occurs it needs to be logged")).logThrowable(
            any(InterruptedException.class));
    }

    @Test
    void testWhenFindByIdFailsThenReturnsNull() throws IOException, InterruptedException {
        when(httpClient.send(any(), any())).thenThrow(IOException.class);
        Food actual = httpRequester.findById(ID);
        assertNull(actual, "When findById() fails it needs to return null");
    }
}
