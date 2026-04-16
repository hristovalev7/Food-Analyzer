package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.request.Query;
import bg.sofia.uni.fmi.mjt.api.request.RequestParameters;
import bg.sofia.uni.fmi.mjt.api.response.APIResponse;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;
import bg.sofia.uni.fmi.mjt.json.NutrientDeserializer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class HttpRequester implements Requester {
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

    public HttpRequester(String apiKey, HttpClient client) {
        this.apiKey = ApiKey.from(apiKey);
        this.httpClient = client;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
            .create();
    }

    @Override
    public Food findById(int id) throws RequesterException {
        URI uri = URI.create(ID_URL + id + QUERY_DELIMITER + Query.from(apiKey, List.of()));
        String response = sendRequest(uri);
        return gson.fromJson(response, Food.class);
    }

    @Override
    public List<Food> findByKeywords(String query) throws RequesterException {
        List<String> keywords = Arrays.stream(query.split(" ")).toList();
        RequestParameters parameters = RequestParameters.builder()
            .setKeywords(keywords)
            .setRequireAllWords(true)
            .setPageSize(MAX_PAGE_SIZE)
            .build();

        URI uri = URI.create(KEYWORDS_URL + Query.from(apiKey, parameters.getParameters()));
        String httpResponse = sendRequest(uri);
        APIResponse response = gson.fromJson(httpResponse, APIResponse.class);
        return response.foods();
    }

    private String sendRequest(URI uri) throws RequesterException {
        HttpRequest request = HttpRequest.newBuilder(uri).build();
        HttpResponse<String> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RequesterException("There was a problem sending a request to the API", e);
        } catch (InterruptedException e) {
            throw new RequesterException("The request was interrupted", e);
        }
        return response.body();
    }
}
