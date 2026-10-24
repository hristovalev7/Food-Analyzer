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
    private static final String JSON_FOOD_BY_ID_RESPONSE =
        "{\"fdcId\":171686,\"description\":\"Acerola, (west indian cherry), raw\",\"publicationDate\":\"4/1/2019\",\"foodNutrients\":[{\"type\":\"FoodNutrient\",\"nutrient\":{\"id\":1004,\"number\":\"204\",\"name\":\"Total lipid (fat)\",\"rank\":800,\"unitName\":\"g\"},\"id\":1631205,\"amount\":0.3,\"dataPoints\":0},{\"type\":\"FoodNutrient\",\"nutrient\":{\"id\":1007,\"number\":\"207\",\"name\":\"Ash\",\"rank\":1000,\"unitName\":\"g\"},\"id\":1631215,\"amount\":0.2,\"dataPoints\":0},{\"nutrient\":{\"id\":2039,\"number\":\"956\",\"name\":\"Carbohydrates\",\"rank\":1100,\"unitName\":\"g\"},\"type\":\"FoodNutrient\"}],\"foodPortions\":[{\"id\":89187,\"gramWeight\":4.8,\"sequenceNumber\":2,\"amount\":1,\"modifier\":\"fruit without refuse\",\"measureUnit\":{\"id\":9999,\"name\":\"undetermined\",\"abbreviation\":\"undetermined\"}},{\"id\":89186,\"gramWeight\":98,\"sequenceNumber\":1,\"amount\":1,\"modifier\":\"cup\",\"measureUnit\":{\"id\":9999,\"name\":\"undetermined\",\"abbreviation\":\"undetermined\"}}],\"dataType\":\"SR Legacy\",\"foodClass\":\"FinalFood\",\"scientificName\":\"Malpighia emarginata\",\"foodComponents\":[],\"foodAttributes\":[{\"id\":3331767,\"value\":\"http://purl.obolibrary.org/obo/NCBITaxon_151847\",\"name\":\"NCBI Taxon\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331768,\"value\":\"http://purl.obolibrary.org/obo/NCBITaxon_35493\",\"name\":\"NCBI Taxon Parent\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331769,\"value\":\"Malpighia emarginata\",\"name\":\"Scientific Name\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331770,\"value\":\"http://purl.obolibrary.org/obo/FOODON_03310823\",\"name\":\"FoodOn Ontology ID #1 For FDC Item\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331771,\"value\":\"acerola (raw)\",\"name\":\"FoodOn Ontology Name #1 For FDC Item\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331772,\"value\":\"http://purl.obolibrary.org/obo/FOODON_00001057\",\"name\":\"Ontology ID For Source\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}},{\"id\":3331773,\"value\":\"plant fruit food product\",\"name\":\"Ontology Name For Source\",\"foodAttributeType\":{\"id\":999,\"name\":\"Attribute\",\"description\":\"Generic attributes\"}}],\"nutrientConversionFactors\":[{\"id\":14353,\"proteinValue\":3.36,\"fatValue\":8.37,\"carbohydrateValue\":3.6,\"type\":\".CalorieConversionFactor\",\"name\":\"Calories From Proximates\"},{\"id\":19637,\"value\":6.25,\"type\":\".ProteinConversionFactor\",\"name\":\"Protein From Nitrogen\"}],\"inputFoods\":[],\"ndbNumber\":9001,\"isHistoricalReference\":true,\"foodCategory\":{\"id\":9,\"code\":\"0900\",\"description\":\"Fruits and Fruit Juices\"}}";
    private static final String JSON_FOOD_BY_KEYWORDS_RESPONSE =
        "{\"totalHits\":2234,\"currentPage\":1,\"totalPages\":1117,\"pageList\":[1,2,3,4,5,6,7,8,9,10],\"foodSearchCriteria\":{\"query\":\"pancake\",\"generalSearchInput\":\"pancake\",\"pageNumber\":1,\"numberOfResultsPerPage\":50,\"pageSize\":2,\"requireAllWords\":false},\"foods\":[{\"fdcId\":2708343,\"description\":\"Chinese pancake\",\"commonNames\":\"\",\"additionalDescriptions\":\"\",\"dataType\":\"Survey (FNDDS)\",\"foodCode\":55501000,\"publishedDate\":\"2024-10-31\",\"foodCategory\":\"Pancakes, waffles, French toast\",\"foodCategoryId\":3304234,\"allHighlightFields\":\"\",\"score\":409.4374,\"microbes\":[],\"foodNutrients\":[{\"nutrientId\":1003,\"nutrientName\":\"Protein\",\"nutrientNumber\":\"203\",\"unitName\":\"G\",\"value\":4.05,\"rank\":600,\"indentLevel\":1,\"foodNutrientId\":34328494},{\"nutrientId\":1004,\"nutrientName\":\"Total lipid (fat)\",\"nutrientNumber\":\"204\",\"unitName\":\"G\",\"value\":0.38,\"rank\":800,\"indentLevel\":1,\"foodNutrientId\":34328495},{\"nutrientId\":1005,\"nutrientName\":\"Carbohydrate, by difference\",\"nutrientNumber\":\"205\",\"unitName\":\"G\",\"value\":45.38,\"rank\":1110,\"indentLevel\":2,\"foodNutrientId\":34328496},{\"nutrientId\":1008,\"nutrientName\":\"Energy\",\"nutrientNumber\":\"208\",\"unitName\":\"KCAL\",\"value\":207,\"rank\":300,\"indentLevel\":1,\"foodNutrientId\":34328497}],\"finalFoodInputFoods\":[{\"foodDescription\":\"Rice, white, long-grain, regular, raw, enriched\",\"gramWeight\":100,\"id\":134525,\"portionCode\":\"0\",\"portionDescription\":\"NONE\",\"unit\":\"GM\",\"rank\":1,\"retentionCode\":432,\"srCode\":20044,\"value\":100},{\"foodDescription\":\"Beverages, water, tap, drinking\",\"gramWeight\":76.2,\"id\":134526,\"portionCode\":\"0\",\"portionDescription\":\"NONE\",\"unit\":\"GM\",\"rank\":2,\"retentionCode\":0,\"srCode\":14411,\"value\":76.2}],\"foodMeasures\":[{\"disseminationText\":\"Quantity not specified\",\"gramWeight\":28,\"id\":302633,\"modifier\":\"90000\",\"rank\":2,\"measureUnitAbbreviation\":\"undetermined\",\"measureUnitName\":\"undetermined\",\"measureUnitId\":9999},{\"disseminationText\":\"1 pancake\",\"gramWeight\":28,\"id\":302632,\"modifier\":\"61602\",\"rank\":1,\"measureUnitAbbreviation\":\"undetermined\",\"measureUnitName\":\"undetermined\",\"measureUnitId\":9999}],\"foodAttributes\":[{\"value\":\"Moisture change: 0%\",\"id\":3321783},{\"value\":\"Pancakes, waffles, French toast\",\"name\":\"WWEIA Category description\",\"id\":3304234},{\"value\":\"4404\",\"name\":\"WWEIA Category number\",\"id\":3304233}],\"foodAttributeTypes\":[{\"name\":\"Adjustments\",\"description\":\"Adjustments made to foods, including moisture changes\",\"id\":1002,\"foodAttributes\":[{\"value\":\"Moisture change: 0%\",\"id\":3321783}]},{\"name\":\"Attribute\",\"description\":\"Generic attributes\",\"id\":999,\"foodAttributes\":[{\"value\":\"Pancakes, waffles, French toast\",\"name\":\"WWEIA Category description\",\"id\":3304234},{\"value\":\"4404\",\"name\":\"WWEIA Category number\",\"id\":3304233}]}],\"foodVersionIds\":[]},{\"fdcId\":2710273,\"description\":\"Pancake syrup\",\"commonNames\":\"\",\"additionalDescriptions\":\"cane;maple;maple cream;buttered blends\",\"dataType\":\"Survey (FNDDS)\",\"foodCode\":91300100,\"publishedDate\":\"2024-10-31\",\"foodCategory\":\"Jams, syrups, toppings\",\"foodCategoryId\":3308094,\"allHighlightFields\":\"\",\"score\":409.4374,\"microbes\":[],\"foodNutrients\":[{\"nutrientId\":1003,\"nutrientName\":\"Protein\",\"nutrientNumber\":\"203\",\"unitName\":\"G\",\"value\":0,\"rank\":600,\"indentLevel\":1,\"foodNutrientId\":34453944},{\"nutrientId\":1004,\"nutrientName\":\"Total lipid (fat)\",\"nutrientNumber\":\"204\",\"unitName\":\"G\",\"value\":0.1,\"rank\":800,\"indentLevel\":1,\"foodNutrientId\":34453945},{\"nutrientId\":1005,\"nutrientName\":\"Carbohydrate, by difference\",\"nutrientNumber\":\"205\",\"unitName\":\"G\",\"value\":69.6,\"rank\":1110,\"indentLevel\":2,\"foodNutrientId\":34453946},{\"nutrientId\":1008,\"nutrientName\":\"Energy\",\"nutrientNumber\":\"208\",\"unitName\":\"KCAL\",\"value\":265,\"rank\":300,\"indentLevel\":1,\"foodNutrientId\":34453947}],\"finalFoodInputFoods\":[{\"foodDescription\":\"Syrups, table blends, pancake, with 2% maple\",\"gramWeight\":100,\"id\":141712,\"portionCode\":\"0\",\"portionDescription\":\"NONE\",\"unit\":\"GM\",\"rank\":1,\"retentionCode\":0,\"srCode\":19360,\"value\":100}],\"foodMeasures\":[{\"disseminationText\":\"1 tablespoon\",\"gramWeight\":20,\"id\":309947,\"modifier\":\"21000\",\"rank\":2,\"measureUnitAbbreviation\":\"undetermined\",\"measureUnitName\":\"undetermined\",\"measureUnitId\":9999},{\"disseminationText\":\"1 single serving container\",\"gramWeight\":60,\"id\":309949,\"modifier\":\"64226\",\"rank\":4,\"measureUnitAbbreviation\":\"undetermined\",\"measureUnitName\":\"undetermined\",\"measureUnitId\":9999},{\"disseminationText\":\"Quantity not specified\",\"gramWeight\":40,\"id\":309948,\"modifier\":\"90000\",\"rank\":3,\"measureUnitAbbreviation\":\"undetermined\",\"measureUnitName\":\"undetermined\",\"measureUnitId\":9999},{\"disseminationText\":\"1 cup\",\"gramWeight\":320,\"id\":309946,\"modifier\":\"10205\",\"rank\":1,\"measureUnitAbbreviation\":\"undetermined\",\"measureUnitName\":\"undetermined\",\"measureUnitId\":9999}],\"foodAttributes\":[{\"value\":\"cane\",\"id\":3317626,\"sequenceNumber\":1},{\"value\":\"8806\",\"name\":\"WWEIA Category number\",\"id\":3308093},{\"value\":\"maple\",\"id\":3317628,\"sequenceNumber\":3},{\"value\":\"maple cream\",\"id\":3317629,\"sequenceNumber\":4},{\"value\":\"buttered blends\",\"id\":3317627,\"sequenceNumber\":2},{\"value\":\"Jams, syrups, toppings\",\"name\":\"WWEIA Category description\",\"id\":3308094},{\"value\":\"Moisture change: 0%\",\"id\":3323713}],\"foodAttributeTypes\":[{\"name\":\"Additional Description\",\"description\":\"Additional descriptions for the food.\",\"id\":1001,\"foodAttributes\":[{\"value\":\"cane\",\"id\":3317626,\"sequenceNumber\":1},{\"value\":\"maple\",\"id\":3317628,\"sequenceNumber\":3},{\"value\":\"maple cream\",\"id\":3317629,\"sequenceNumber\":4},{\"value\":\"buttered blends\",\"id\":3317627,\"sequenceNumber\":2}]},{\"name\":\"Adjustments\",\"description\":\"Adjustments made to foods, including moisture changes\",\"id\":1002,\"foodAttributes\":[{\"value\":\"Moisture change: 0%\",\"id\":3323713}]},{\"name\":\"Attribute\",\"description\":\"Generic attributes\",\"id\":999,\"foodAttributes\":[{\"value\":\"8806\",\"name\":\"WWEIA Category number\",\"id\":3308093},{\"value\":\"Jams, syrups, toppings\",\"name\":\"WWEIA Category description\",\"id\":3308094}]}],\"foodVersionIds\":[]}],\"aggregations\":{\"dataType\":{\"Branded\":2147,\"Survey (FNDDS)\":64,\"SR Legacy\":23},\"nutrients\":{}}}";
    private static final Character QUERY_DELIMITER = '?';
    private static final String SCHEME = "https://";
    private static final String HOST = "api.nal.usda.gov/fdc";
    private static final String KEYWORDS_ENDPOINT = "/v1/foods/search";
    private static final String ID_ENDPOINT = "/v1/food/";
    private static final String KEYWORDS_URL = SCHEME + HOST + KEYWORDS_ENDPOINT + QUERY_DELIMITER;
    private static final String ID_URL = SCHEME + HOST + ID_ENDPOINT;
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

    @Test
    void testWhenFindByKeywordsThenReturnsCorrectListOfFoods() throws IOException, InterruptedException {
        HttpResponse<String> mockHttpResponse = Mockito.mock();
        when(mockHttpResponse.body()).thenReturn(JSON_FOOD_BY_KEYWORDS_RESPONSE);
        when(httpClient.send(any(), eq(HttpResponse.BodyHandlers.ofString()))).thenReturn(mockHttpResponse);
        int id1 = 2708343;
        Nutrient nutrient1 = new Nutrient("Protein", "G", 4.05, 1003);
        Nutrient nutrient2 = new Nutrient("Total lipid (fat)", "G", 0.38, 1004);
        Nutrient nutrient3 = new Nutrient("Carbohydrate, by difference", "G", 45.38, 1005);
        Nutrient nutrient4 = new Nutrient("Energy", "KCAL", 207.0, 1008);
        Food expectedFood1 =
            new Food("Chinese pancake", id1, null, null, List.of(nutrient1, nutrient2, nutrient3, nutrient4));

        int id2 = 2710273;
        nutrient1 = new Nutrient("Protein", "G", 0.0, 1003);
        nutrient2 = new Nutrient("Total lipid (fat)", "G", 0.1, 1004);
        nutrient3 = new Nutrient("Carbohydrate, by difference", "G", 69.6, 1005);
        nutrient4 = new Nutrient("Energy", "KCAL", 265.0, 1008);
        Food expectedFood2 =
            new Food("Pancake syrup", id2, null, null, List.of(nutrient1, nutrient2, nutrient3, nutrient4));
        List<Food> expected = List.of(expectedFood1, expectedFood2);
        List<Food> actual = httpRequester.findByKeywords("query");
        assertEquals(expected, actual);
    }
}
