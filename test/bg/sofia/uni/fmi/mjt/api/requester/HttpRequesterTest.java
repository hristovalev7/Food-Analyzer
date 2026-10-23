package bg.sofia.uni.fmi.mjt.api.requester;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.request.Query;
import bg.sofia.uni.fmi.mjt.api.request.RequestParameters;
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
import java.net.http.HttpResponse;
import java.util.Arrays;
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
    private static final String JSON_FOOD_BY_ID_RESPONSE =
        "{\"fdcId\":171686,\"description\":\"Acerola, (west indian cherry), raw\",\"publicationDate\":\"4/1/2019\",\"foodNutrients\":[{\"type\":\"FoodNutrient\",\"nutrient\":{\"id\":1004,\"number\":\"204\",\"name\":\"Total lipid (fat)\",\"rank\":800,\"unitName\":\"g\"},\"id\":1631205,\"amount\":0.3,\"dataPoints\":0},{\"type\":\"FoodNutrient\",\"nutrient\":{\"id\":1007,\"number\":\"207\",\"name\":\"Ash\",\"rank\":1000,\"unitName\":\"g\"},\"id\":1631215,\"amount\":0.2,\"dataPoints\":0},{\"nutrient\":{\"id\":2039,\"number\":\"956\",\"name\":\"Carbohydrates\",\"rank\":1100,\"unitName\":\"g\"},\"type\":\"FoodNutrient\"}],\"foodPortions\":[{\"id\":89187,\"gramWeight\":4.8,\"sequenceNumber\":2,\"amount\":1,\"modifier\":\"fruit without refuse\",\"measureUnit\":{\"id\":9999,\"name\":\"undetermined\",\"abbreviation\":\"undetermined\"}},{\"id\":89186,\"gramWeight\":98,\"sequenceNumber\":1,\"amount\":1,\"modifier\":\"cup\",\"measureUnit\":{\"id\":9999,\"name\":\"undetermined\",\"abbreviation\":\"undetermined\"}}],\"dataType\":\"SR Legacy\",\"foodClass\":\"FinalFood\",\"scientificName\":\"Malpighia emarginata\",\"foodComponents\":[],\"foodAttributes\":[{\"id\":3331767,\"value\":\"http://purl.obolibrary.org/obo/NCBITaxon_151847\",\"name\":\"NCBI Taxon\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331768,\"value\":\"http://purl.obolibrary.org/obo/NCBITaxon_35493\",\"name\":\"NCBI Taxon Parent\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331769,\"value\":\"Malpighia emarginata\",\"name\":\"Scientific Name\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331770,\"value\":\"http://purl.obolibrary.org/obo/FOODON_03310823\",\"name\":\"FoodOn Ontology ID #1 For FDC Item\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331771,\"value\":\"acerola (raw)\",\"name\":\"FoodOn Ontology Name #1 For FDC Item\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331772,\"value\":\"http://purl.obolibrary.org/obo/FOODON_00001057\",\"name\":\"Ontology ID For Source\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331773,\"value\":\"plant fruit food product\",\"name\":\"Ontology Name For Source\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}}],\"nutrientConversionFactors\":[{\"id\":14353,\"proteinValue\":3.36,\"fatValue\":8.37,\"carbohydrateValue\":3.6,\"type\":\".CalorieConversionFactor\",\"name\":\"Calories From Proximates\"},{\"id\":19637,\"value\":6.25,\"type\":\".ProteinConversionFactor\",\"name\":\"Protein From Nitrogen\"}],\"inputFoods\":[],\"ndbNumber\":9001,\"isHistoricalReference\":true,\"foodCategory\":{\"id\":9,\"code\":\"0900\",\"description\":\"Fruits and Fruit Juices\"}}";
    private static final int MAX_PAGE_SIZE = 5;

    private final ApiKey apiKey = ApiKey.from("API_KEY");
    private final HttpClient httpClient = Mockito.mock();
    private final Gson gson = new GsonBuilder()
        .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
        .create();
    private final Logger logger = Mockito.mock();
    private final HttpRequester httpRequester = new HttpRequester(apiKey, httpClient, gson, logger);

    @Test
    void testWhenFindByIdCalledThenCorrectEndpointIsQueried() throws IOException, InterruptedException {
        int id = 1;
        String expectedUriString = ID_URL + id + QUERY_DELIMITER + Query.from(apiKey, List.of());
        URI expectedUri = URI.create(expectedUriString);
        HttpRequest expectedRequest = HttpRequest.newBuilder(expectedUri).build();
        httpRequester.findById(id);
        verify(httpClient, description("When findById() is called it needs toq query " + expectedUriString)).send(
            eq(expectedRequest), any());
    }

    @Test
    void testWhenFindByIdFailsBecauseOfIOExceptionThenLogged() throws IOException, InterruptedException {
        int id = 1;
        when(httpClient.send(any(), any())).thenThrow(IOException.class);
        httpRequester.findById(id);
        verify(logger, description("When an IOException occurs it needs to be logged")).logThrowable(
            any(IOException.class));
    }

    @Test
    void testWhenFindByIdFailsBecauseOfInterruptedExceptionThenLogged() throws IOException, InterruptedException {
        int id = 1;
        when(httpClient.send(any(), any())).thenThrow(InterruptedException.class);
        httpRequester.findById(id);
        verify(logger, description("When an InterruptedException occurs it needs to be logged")).logThrowable(
            any(InterruptedException.class));
    }

    @Test
    void testWhenFindByIdFailsThenReturnsNull() throws IOException, InterruptedException {
        int id = 1;
        when(httpClient.send(any(), any())).thenThrow(IOException.class);
        Food actual = httpRequester.findById(id);
        assertNull(actual, "When findById() fails it needs to return null");
    }

    @Test
    void testWhenFindByIdThenReturnsCorrectFoodObject() throws IOException, InterruptedException {
        HttpResponse<String> mockHttpResponse = Mockito.mock();
        when(mockHttpResponse.body()).thenReturn(JSON_FOOD_BY_ID_RESPONSE);
        when(httpClient.send(any(), eq(HttpResponse.BodyHandlers.ofString()))).thenReturn(mockHttpResponse);
        int id = 171686;
        Nutrient nutrient1 = new Nutrient("Total lipid (fat)", "g", 0.3, 1004);
        Nutrient nutrient2 = new Nutrient("Ash", "g", 0.2, 1007);
        Nutrient nutrient3 = new Nutrient("Carbohydrates", "g", null, 2039);
        Food expected =
            new Food("Acerola, (west indian cherry), raw", id, null, null, List.of(nutrient1, nutrient2, nutrient3));

        Food actual = httpRequester.findById(id);
        assertEquals(expected, actual);
    }

    @Test
    void testWhenFindByKeywordsCalledThenCorrectEndpointIsQueried() throws IOException, InterruptedException {
        String query = "keyword1 keyword2";
        List<String> keywords = Arrays.stream(query.split(" ")).toList();
        RequestParameters parameters = RequestParameters.builder()
            .setKeywords(keywords)
            .setRequireAllWords(true)
            .setPageSize(MAX_PAGE_SIZE)
            .build();
        String expectedUriString = KEYWORDS_URL + Query.from(apiKey, parameters.getParameters());
        URI expectedUri = URI.create(expectedUriString);
        HttpRequest expectedRequest = HttpRequest.newBuilder(expectedUri).build();
        httpRequester.findByKeywords(query);
        verify(httpClient, description("When findByKeywords() is called it needs to query " + expectedUriString)).send(
            eq(expectedRequest), any());
    }

    @Test
    void testWhenFindByKeywordsFailsBecauseOfIOExceptionThenLogged() throws IOException, InterruptedException {
        when(httpClient.send(any(), any())).thenThrow(IOException.class);
        httpRequester.findByKeywords("keyword");
        verify(logger, description("When an IOException occurs it needs to be logged")).logThrowable(
            any(IOException.class));
    }

    @Test
    void testWhenFindByKeywordsFailsBecauseOfInterruptedExceptionThenLogged() throws IOException, InterruptedException {
        when(httpClient.send(any(), any())).thenThrow(InterruptedException.class);
        httpRequester.findByKeywords("keyword");
        verify(logger, description("When an InterruptedException occurs it needs to be logged")).logThrowable(
            any(InterruptedException.class));
    }

    @Test
    void testWhenFindByKeywordsFailsThenReturnsNull() throws IOException, InterruptedException {
        when(httpClient.send(any(), any())).thenThrow(IOException.class);
        List<Food> actual = httpRequester.findByKeywords("keyword");
        assertNull(actual, "When findByKeywords() fails it needs to return null");
    }
}
