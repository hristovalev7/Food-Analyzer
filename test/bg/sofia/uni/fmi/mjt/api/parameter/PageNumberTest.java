package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PageNumberTest {
    private static final int PAGE_NUMBER = 7;

    private final PageNumber pageNumber = PageNumber.from(PAGE_NUMBER);

    @Test
    void testUrlParameter() {
        String expected = "page=" + PAGE_NUMBER;
        String actual = pageNumber.urlParameter();
        assertEquals(expected, actual, "The page parameter needs to be in the format: page=<pageNumber>");
    }

    @Test
    void testPageZero() {
        assertThrows(IllegalArgumentException.class, () -> PageNumber.from(0),
            "IllegalArgumentException needs to be thrown when page is zero");
    }

    @Test
    void testPageNegative() {
        assertThrows(IllegalArgumentException.class, () -> PageNumber.from(-1),
            "IllegalArgumentException needs to be thrown when page is negative");
    }
}
