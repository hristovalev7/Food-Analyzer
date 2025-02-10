package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import bg.sofia.uni.fmi.mjt.api.response.Response;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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
    private final Gson gson;

    public Requester(String apiKey, HttpClient client) {
        this.apiKey = ApiKey.from(apiKey);
        this.httpClient = client;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
            .create();
    }

    public Food findById(int id) {
        URI uri = URI.create(ID_URL + id + QUERY_DELIMITER + Query.from(apiKey, List.of()));
        HttpResponse<String> response = sendRequest(uri);
        return gson.fromJson(response.body(), Food.class);
    }

    public List<Food> findByKeywords(List<String> keywords) {
        RequestParameters parameters = RequestParameters.builder()
            .setKeywords(keywords)
            .setRequireAllWords(true)
            .setPageSize(MAX_PAGE_SIZE)
            .build();

        Response response = request(parameters);
        return response.foods();
    }

    /*
    private List<Food> requestRemaining(Response firstResponse, List<String> keywords) {
        List<Food> foods = new ArrayList<>();
        int currentPage = firstResponse.currentPage();
        int totalPages = firstResponse.totalPages();

        while (currentPage <= totalPages) {
            RequestParameters parameters = RequestParameters.builder()
                .setKeywords(keywords)
                .setPageNumber(currentPage + 1)
                .setRequireAllWords(true)
                .setPageSize(MAX_PAGE_SIZE)
                .build();

            Response currentResponse = request(parameters);
            foods.addAll(currentResponse.foods());
            ++currentPage;
        }

        return foods;
    }*/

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
            //TODO: don't throw log, instead
            throw new UncheckedIOException("There was an error while sending the request", e);
        } catch (InterruptedException e) {
            //TODO: don't throw log, instead
            throw new RuntimeException("Interrupted while sending the request", e);
        }

        //TODO: handle the response code if
        // If it is an error then throw a checked exception

        return response;
    }
}
