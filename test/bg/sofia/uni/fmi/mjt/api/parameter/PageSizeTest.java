package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PageSizeTest {
    private static final int PAGE_SIZE = 50;
    private static final String URL_PARAMETER = "pageSize=";

    @Test
    void testWhenPageSizeCreatedThenTheCorrectUrlParameterIsGenerated() {
        String expectedUrlParameter = URL_PARAMETER + PAGE_SIZE;
        String actualUrlParameter = PageSize.from(PAGE_SIZE).urlParameter();
        assertEquals(expectedUrlParameter, actualUrlParameter,
            "The page size parameter needs to be " + URL_PARAMETER + "the value of the page size");
    }

    @Test
    void testWhenPageSizeZeroIsCreatedThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PageSize.from(0),
            "When page size is set to zero an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenPageSizeNegativeIsCreatedThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PageSize.from(-1),
            "When page size is negative an IllegalArgumentException needs to be thrown");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithSamePageSizeThenReturnsTrue() {
        Parameter pageSize1 = PageSize.from(10);
        Parameter pageSize2 = PageSize.from(10);
        assertEquals(pageSize1, pageSize2,
            "Two different objects with the same pageSize field need to be treated as equal");
        assertEquals(pageSize1.hashCode(), pageSize2.hashCode(),
            "Two different objects that are treated as equal need to have the same hashCode");
    }

    @Test
    void testWhenEqualsCalledOnDifferentObjectsWithDifferentPageSizeThenReturnsFalse() {
        Parameter pageSize1 = PageSize.from(10);
        Parameter pageSize2 = PageSize.from(20);
        assertNotEquals(pageSize1, pageSize2,
            "Two different objects with a different pageSize field need to be treated as different");
    }
}
