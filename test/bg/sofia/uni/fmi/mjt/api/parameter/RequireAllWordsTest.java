package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequireAllWordsTest {
    private static final boolean REQUIRE_ALL_WORDS = true;
    private final RequireAllWords requireAllWords = RequireAllWords.from(REQUIRE_ALL_WORDS);

    @Test
    void testUrlParameter() {
        String expected = "requireAllWords=" + REQUIRE_ALL_WORDS;
        String actual = requireAllWords.urlParameter();
        assertEquals(expected, actual, "The pageSize parameter needs to be in the format: pageSize=<pageSize>");
    }
}
