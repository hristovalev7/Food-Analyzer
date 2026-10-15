package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequireAllWordsTest {
    private static final boolean REQUIRE_ALL_WORDS = true;
    private static final String URL_PARAMETER = "requireAllWords=";

    @Test
    void testWhenRequireAllWordsCreatedThenTheCorrectUrlParameterIsGenerated() {
        String expectedUrlParameter = URL_PARAMETER + REQUIRE_ALL_WORDS;
        String actualUrlParameter = RequireAllWords.from(REQUIRE_ALL_WORDS).urlParameter();
        assertEquals(expectedUrlParameter, actualUrlParameter,
            "The require all words parameters needs to be " + URL_PARAMETER + "the value of the boolean");
    }
}
