package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class KeywordsTest {
    private static final String URL_PARAMETER = "query=";
    private static final Character KEYWORD_SEPARATOR = '+';
    private static final List<String> KEYWORDS = List.of("pancake", "coca-cola");

    @Test
    void testWhenKeywordsCreatedThenTheCorrectUrlParameterIsGenerated() {
        StringBuilder expectedUrlParameterBuilder = new StringBuilder(URL_PARAMETER);
        for (String keyword : KEYWORDS) {
            expectedUrlParameterBuilder.append(keyword);
            expectedUrlParameterBuilder.append(KEYWORD_SEPARATOR);
        }
        expectedUrlParameterBuilder.deleteCharAt(expectedUrlParameterBuilder.length() - 1);
        String expectedUrlParameter = expectedUrlParameterBuilder.toString();
        String actualUrlParameter = Keywords.from(KEYWORDS).urlParameter();
        assertEquals(expectedUrlParameter, actualUrlParameter,
            "The keywords parameters needs to be " + URL_PARAMETER + "<keyword_1>" + KEYWORD_SEPARATOR + "<keyword_2>" +
                KEYWORD_SEPARATOR + "..." + KEYWORD_SEPARATOR + "<keyword_n>");
    }

    @Test
    void testWhenNullGivenThenIllegalArgumentExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Keywords.from(null),
            "When null is given as the list of keywords an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithSameKeywordsThenReturnsTrue() {
        Parameter keywords1 = Keywords.from(List.of("pancake", "banitsa"));
        Parameter keywords2 = Keywords.from(List.of("pancake", "banitsa"));
        assertEquals(keywords1, keywords2,
            "Two different objects with the same keywords field need to be treated as equal");
        assertEquals(keywords1.hashCode(), keywords2.hashCode(),
            "Two different objects that are treated as equal need to have the same hashCode");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithDifferentKeywordsThenReturnsFalse() {
        Parameter keywords1 = Keywords.from(List.of("pancake", "banitsa"));
        Parameter keywords2 = Keywords.from(List.of("pancake"));
        assertNotEquals(keywords1, keywords2,
            "Two different objects with a different keywords field need to be treated as different");
    }
}
