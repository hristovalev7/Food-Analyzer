package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import bg.sofia.uni.fmi.mjt.api.response.APIResponse;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class HttpRequester {
    private static final Character QUERY_DELIMITER = '?';
    private static final String SCHEME = "https://";
    private static final String HOST = "api.nal.usda.gov/fdc";
    private static final String KEYWORDS_ENDPOINT = "/v1/foods/search";
    private static final String ID_ENDPOINT = "/v1/food/";
    private static final String KEYWORDS_URL = SCHEME + HOST + KEYWORDS_ENDPOINT + QUERY_DELIMITER;
    private static final String ID_URL = SCHEME + HOST + ID_ENDPOINT;
    private static final String EMPTY_RESPONSE = "{}";
    private static final int MAX_PAGE_SIZE = 200;

    private final ApiKey apiKey;
    private final HttpClient httpClient;
    private final Cache cache;
    private final Logger logger;
    private final Gson gson;

    public HttpRequester(String apiKey, HttpClient client, Cache cache, Logger logger) {
        this.apiKey = ApiKey.from(apiKey);
        this.httpClient = client;
        this.cache = cache;
        this.logger = logger;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
            .create();
    }

    public Food findByBarcode(String barcode) {
        Integer id = cache.getID(barcode);
        if (id == null) {
            return null;
        }

        return findById(id);
    }

    public Food findById(int id) {
        Food food = cache.getById(id);
        if (food != null) {
            return food;
        }

        Food result = requestById(id);
        cache.cacheFood(result);
        return result;
    }

    private Food requestById(int id) {
        URI uri = URI.create(ID_URL + id + QUERY_DELIMITER + Query.from(apiKey, List.of()));
        String response = sendRequest(uri);
        return gson.fromJson(response, Food.class);
    }

    public List<Food> findByKeywords(String query) {
        List<Food> foods = cache.getByQuery(query);
        if (foods != null) {
            return foods;
        }

        List<String> keywords = Arrays.stream(query.split(" ")).toList();
        List<Food> result = requestByKeywords(keywords);
        cache.cacheQuery(query, result);
        return result;
    }

    private List<Food> requestByKeywords(List<String> keywords) {
        RequestParameters parameters = RequestParameters.builder()
            .setKeywords(keywords)
            .setRequireAllWords(true)
            .setPageSize(MAX_PAGE_SIZE)
            .build();

        APIResponse response = request(parameters);
        return response.foods();
    }

    private APIResponse request(RequestParameters parameters) {
        URI uri = URI.create(KEYWORDS_URL + Query.from(apiKey, parameters.getParameters()));
        String httpResponse = sendRequest(uri);
        return gson.fromJson(httpResponse, APIResponse.class);
    }

    private String sendRequest(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri).build();
        HttpResponse<String> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            logger.logException(e);
            return EMPTY_RESPONSE;
        }

        logger.logMessage("Received a response with code: " + response.statusCode());
        return response.body();
    }
}
