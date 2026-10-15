package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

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

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithSameRequireAllWordsThenReturnsTrue() {
        Parameter requireAllWords1 = RequireAllWords.from(true);
        Parameter requireAllWords2 = RequireAllWords.from(true);
        assertEquals(requireAllWords1, requireAllWords2,
            "Two different object with the same requireAllWords field need to be treated as equal");
        assertEquals(requireAllWords1.hashCode(), requireAllWords2.hashCode(),
            "Two different objects with the same requireAllWords that are treated as equal need to have the same hashCode");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithDifferentRequireAllWordsThenReturnsFalse() {
        Parameter requireAllWords1 = RequireAllWords.from(true);
        Parameter requireAllWords2 = RequireAllWords.from(false);
        assertNotEquals(requireAllWords1, requireAllWords2,
            "Two different objects with different requireAllWords fields need to be treated as different");
    }
}
