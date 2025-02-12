package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class KeywordsTest {
    private final Keywords keywords = Keywords.from(List.of("word1", "word2", "word3"));

    @Test
    void testUrlParameter() {
        String expected = "query=word1+word2+word3";
        String actual = keywords.urlParameter();
        assertEquals(expected, actual, "The url parameter needs to be in the format: q=<word1>+<word2>+<word3>");
    }

    @Test
    void testKeywordsNull() {
        assertThrows(IllegalArgumentException.class, () -> Keywords.from(null),
            "IllegalArgumentException needs to be thrown when keywords is null");
    }
}
