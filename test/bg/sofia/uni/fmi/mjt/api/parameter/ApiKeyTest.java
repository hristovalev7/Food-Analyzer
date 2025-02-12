package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ApiKeyTest {
    private final ApiKey apiKey = ApiKey.from("API_KEY");

    @Test
    void testUrlParameter() {
        String expected = "api_key=API_KEY";
        String actual = apiKey.urlParameter();
        assertEquals(expected, actual, "The apiKey parameter should be in the format \"apiKey=API_KEY\"");
    }

    @Test
    void testApiKeyNull() {
        assertThrows(IllegalArgumentException.class, () -> ApiKey.from(null),
            "IllegalArgumentException needs to be thrown when apiKey is null");
    }

    @Test
    void testApiKeyEmpty() {
        assertThrows(IllegalArgumentException.class, () -> ApiKey.from(""),
            "IllegalArgumentException needs to be thrown when apiKey is empty");
    }
}
