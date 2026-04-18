package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.request.Query;
import bg.sofia.uni.fmi.mjt.api.request.RequestParameters;
import bg.sofia.uni.fmi.mjt.api.response.APIResponse;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.exception.RequesterException;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import com.google.gson.Gson;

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
    private final Logger logger;

    public HttpRequester(String apiKey, HttpClient client, Gson gson, Logger logger) {
        this.apiKey = ApiKey.from(apiKey);
        this.httpClient = client;
        this.gson = gson;
        this.logger = logger;
    }

    @Override
    public Food findById(int id) throws RequesterException {
        URI uri = URI.create(ID_URL + id + QUERY_DELIMITER + Query.from(apiKey, List.of()));
        HttpResponse<String> httpResponse = sendRequest(uri);
        if (httpResponse == null) {
            return null;
        }
        return gson.fromJson(httpResponse.body(), Food.class);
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
        HttpResponse<String> httpResponse = sendRequest(uri);
        if (httpResponse == null) {
            return null;
        }
        APIResponse response = gson.fromJson(httpResponse.body(), APIResponse.class);
        return response.foods();
    }

    private HttpResponse<String> sendRequest(URI uri) throws RequesterException {
        HttpRequest request = HttpRequest.newBuilder(uri).build();
        HttpResponse<String> response = null;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            logger.logThrowable(e);
        }

        return response;
    }
}
