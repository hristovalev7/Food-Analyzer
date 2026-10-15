package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ApiKeyTest {
    private static final String URL_PARAMETER = "api_key=";
    private static final String API_KEY = "API_KEY";

    @Test
    void testWhenApiKeyCreatedThenTheCorrectUrlParameterIsGenerated() {
        String expectedUrlParameter = URL_PARAMETER + API_KEY;
        ApiKey actualApiKey = ApiKey.from(API_KEY);
        String actualUrlParameter = actualApiKey.urlParameter();
        assertEquals(expectedUrlParameter, actualUrlParameter,
            "The api key parameter needs to be " + URL_PARAMETER + API_KEY);
    }

    @Test
    void testWhenNullGivenThenIllegalArgumentExceptionIsThrown() {
        assertThrows(IllegalArgumentException.class, () -> ApiKey.from(null),
            "When null is given as the API key an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenBlankStringGivenThenIllegalArgumentExceptionIsThrown() {
        assertThrows(IllegalArgumentException.class, () -> ApiKey.from(""),
            "When a blank string is given as the API key an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithSameApiKeyStringThenReturnsTrue() {
        Parameter apiKey1 = ApiKey.from("API_KEY");
        Parameter apiKey2 = ApiKey.from("API_KEY");
        assertEquals(apiKey1, apiKey2,
            "Two different objects with the same apiKey field need to be treated as equal");
        assertEquals(apiKey1.hashCode(), apiKey2.hashCode(),
            "Two different objects that are treated as equal need to have the same hashCode");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithDifferentApiKeyStringThenReturnsFalse() {
        Parameter apiKey1 = ApiKey.from("API_KEY1");
        Parameter apiKey2 = ApiKey.from("API_KEY2");
        assertNotEquals(apiKey1, apiKey2,
            "Two different objects with a different apiKey field need to be treated as different");
    }
}
