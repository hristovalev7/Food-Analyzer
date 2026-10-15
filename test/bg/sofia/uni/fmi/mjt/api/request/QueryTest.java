package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.parameter.Keywords;
import bg.sofia.uni.fmi.mjt.api.parameter.PageNumber;
import bg.sofia.uni.fmi.mjt.api.parameter.PageSize;
import bg.sofia.uni.fmi.mjt.api.parameter.Parameter;
import bg.sofia.uni.fmi.mjt.api.parameter.RequireAllWords;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class QueryTest {
    private static final ApiKey API_KEY = ApiKey.from("API_KEY");
    private static final Parameter KEYWORDS = Keywords.from(List.of("pancake", "coca-cola"));
    private static final Parameter PAGE_NUMBER = PageNumber.from(1);
    private static final Parameter PAGE_SIZE = PageSize.from(50);
    private static final Parameter REQUIRE_ALL_WORDS = RequireAllWords.from(true);
    private static final Character PARAMETER_SEPARATOR = '&';

    @Test
    void testWhenParametersGivenThenAllAreIncluded() {
        String actual = Query.from(API_KEY, List.of(KEYWORDS, PAGE_NUMBER, PAGE_SIZE, REQUIRE_ALL_WORDS));

        assertTrue(actual.contains(KEYWORDS.urlParameter()), "Keywords needs to be included in the query");
        assertTrue(actual.contains(PAGE_NUMBER.urlParameter()), "Page number needs to be included in the query");
        assertTrue(actual.contains(PAGE_SIZE.urlParameter()), "Page size needs to be included in the query");
        assertTrue(actual.contains(REQUIRE_ALL_WORDS.urlParameter()),
            "Require all words needs to be included in the query");
        assertTrue(actual.contains(API_KEY.urlParameter()), "The Api key needs to be included in the query");
    }

    @Test
    void testWhenParametersGivenThenAllAreIncludedInCorrectOrder() {
        String expected = KEYWORDS.urlParameter() + PARAMETER_SEPARATOR + PAGE_NUMBER.urlParameter() +
            PARAMETER_SEPARATOR + PAGE_SIZE.urlParameter() + PARAMETER_SEPARATOR +
            REQUIRE_ALL_WORDS.urlParameter() + PARAMETER_SEPARATOR + API_KEY.urlParameter();

        String actual = Query.from(API_KEY, List.of(KEYWORDS, PAGE_NUMBER, PAGE_SIZE, REQUIRE_ALL_WORDS));

        assertEquals(expected, actual,
            "The parameters need to be in the order they were in the parameter list and the API key needs to eb the last parameter");
    }
}
