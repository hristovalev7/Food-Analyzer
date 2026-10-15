package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PageNumberTest {
    private static final int PAGE_NUMBER = 1;
    private static final String URL_PARAMETER = "page=";

    @Test
    void testWhenPageNumberCreatedThenTheCorrectUrlParameterIsGenerated() {
        String expectedUrlParameter = URL_PARAMETER + PAGE_NUMBER;
        String actualUrlParameter = PageNumber.from(PAGE_NUMBER).urlParameter();
        assertEquals(expectedUrlParameter, actualUrlParameter,
            "The page number parameter needs to be " + URL_PARAMETER + "the value of the page number");
    }

    @Test
    void testWhenPageNumberZeroIsCreatedThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PageNumber.from(0),
            "When page number is set to zero an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenPageNumberNegativeIsCreatedThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PageNumber.from(-1),
            "When page number is negative an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithSamePageNumberThenReturnsTrue() {
        Parameter pageNumber1 = PageNumber.from(1);
        Parameter pageNumber2 = PageNumber.from(1);
        assertEquals(pageNumber1, pageNumber2,
            "Two different objects with the same pageNumber field need to be treated as equal");
        assertEquals(pageNumber1.hashCode(), pageNumber2.hashCode(),
            "Two different objects that are treated as equal need to have the same hashCode");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithDifferentPageNumberThenReturnsFalse() {
        Parameter pageNumber1 = PageNumber.from(1);
        Parameter pageNumber2 = PageNumber.from(2);
        assertNotEquals(pageNumber1, pageNumber2,
            "Two different objects with a different pageNumber field need to be treated as different");
    }

}
