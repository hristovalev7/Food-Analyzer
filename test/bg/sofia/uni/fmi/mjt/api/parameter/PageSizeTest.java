package bg.sofia.uni.fmi.mjt.api.parameter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PageSizeTest {
    private static final int PAGE_SIZE = 1;

    private final PageSize pageSize = PageSize.from(PAGE_SIZE);

    @Test
    void testUrlParameter() {
        String expected = "pageSize=" + PAGE_SIZE;
        String actual = pageSize.urlParameter();
        assertEquals(expected, actual, "The pageSize parameter needs to be in the format: pageSize=<pageSize>");
    }

    @Test
    void testPageSizeZero() {
        assertThrows(IllegalArgumentException.class, () -> PageSize.from(0),
            "IllegalArgumentException needs to be thrown when pageSize is zero");
    }

    @Test
    void testPageSizeNegative() {
        assertThrows(IllegalArgumentException.class, () -> PageSize.from(-1),
            "IllegalArgumentException needs to be thrown when pageSize is negative");
    }
}
