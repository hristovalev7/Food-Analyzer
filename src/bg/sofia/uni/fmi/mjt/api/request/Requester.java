package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import bg.sofia.uni.fmi.mjt.api.response.Response;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import bg.sofia.uni.fmi.mjt.server.cache.Cache;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class Requester {
    private static final Character QUERY_DELIMITER = '?';
    private static final String SCHEME = "https://";
    private static final String HOST = "api.nal.usda.gov/fdc";
    private static final String KEYWORDS_ENDPOINT = "/v1/foods/search";
    private static final String ID_ENDPOINT = "/v1/food/";
    private static final String KEYWORDS_URL = SCHEME + HOST + KEYWORDS_ENDPOINT + QUERY_DELIMITER;
    private static final String ID_URL = SCHEME + HOST + ID_ENDPOINT;
    private static final int MAX_PAGE_SIZE = 200;

    private final ApiKey apiKey;
    private final HttpClient httpClient;
    private final Cache cache;
    private final Gson gson;

    public Requester(String apiKey, HttpClient client, Cache cache) {
        this.apiKey = ApiKey.from(apiKey);
        this.httpClient = client;
        this.cache = cache;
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

        if (food == null) {
            Food result = requestById(id);
            cache.cache(result);
            return result;
        }

        return food;
    }

    private Food requestById(int id) {
        URI uri = URI.create(ID_URL + id + QUERY_DELIMITER + Query.from(apiKey, List.of()));
        HttpResponse<String> response = sendRequest(uri);
        return gson.fromJson(response.body(), Food.class);
    }

    public List<Food> findByKeywords(String query) {
        List<Food> foods = cache.getByQuery(query);

        if (foods == null) {
            List<String> keywords = Arrays.stream(query.split(" ")).toList();
            List<Food> result = requestByKeywords(keywords);
            cache.cache(query, result);
            return result;
        }

        return foods;
    }

    private List<Food> requestByKeywords(List<String> keywords) {
        RequestParameters parameters = RequestParameters.builder()
            .setKeywords(keywords)
            .setRequireAllWords(true)
            .setPageSize(MAX_PAGE_SIZE)
            .build();

        Response response = request(parameters);
        return response.foods();
    }

    private Response request(RequestParameters parameters) {
        URI uri = URI.create(KEYWORDS_URL + Query.from(apiKey, parameters.getParameters()));
        HttpResponse<String> httpResponse = sendRequest(uri);
        return gson.fromJson(httpResponse.body(), Response.class);
    }

    private HttpResponse<String> sendRequest(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri).build();
        HttpResponse<String> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            //TODO: don't throw, log instead
            throw new UncheckedIOException("There was an error while sending the request", e);
        } catch (InterruptedException e) {
            //TODO: don't throw, log instead
            throw new RuntimeException("Interrupted while sending the request", e);
        }

        //TODO: log the response!!!!

        return response;
    }
}
