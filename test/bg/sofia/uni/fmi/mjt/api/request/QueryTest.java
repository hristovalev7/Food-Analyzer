package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class QueryTest {
    private final ApiKey apiKey = ApiKey.from("API_KEY");

    @Test
    void testQueryFromAllParameters() {
        RequestParameters requestParameters = RequestParameters.builder()
            .setKeywords(List.of("keyword1", "keyword2"))
            .setPageNumber(1)
            .setPageSize(1)
            .setRequireAllWords(true)
            .build();
        String expected = "query=keyword1+keyword2" +
            "&page=1" +
            "&pageSize=1" +
            "&requireAllWords=true" +
            "&api_key=API_KEY";
        String actual = Query.from(apiKey, requestParameters.getParameters());
        assertEquals(expected, actual, "All parameters in the requestParameters object need to be added");
    }

    @Test
    void testNoParameters() {
        RequestParameters requestParameters = RequestParameters.builder().build();
        String expected = "api_key=API_KEY";
        String actual = Query.from(apiKey, requestParameters.getParameters());
        assertEquals(expected, actual,
            "Only the api key needs to be in the query");
    }
}
