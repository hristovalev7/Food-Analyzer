package bg.sofia.uni.fmi.mjt.api.response;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FoodTest {
    @Test
    void testIsBlankAllNull() {
        Food food = new Food(null, 0, null, null, null);
        assertTrue(food.isBlank());
    }

    @Test
    void testIsBlankOnlyDescriptionNull() {
        Food food = new Food(null, 1, "barcode", "ingredient", List.of());
        assertFalse(food.isBlank());
    }

    @Test
    void testIsBlankOnlyIDNull() {
        Food food = new Food("description", 0, "barcode", "ingredient", List.of());
        assertFalse(food.isBlank());
    }

    @Test
    void testIsBlankOnlyBarcodeNull() {
        Food food = new Food("description", 1, null, "ingredient", List.of());
        assertFalse(food.isBlank());
    }

    @Test
    void testIsBlankOnlyNutrientsNull() {
        Food food = new Food("description", 1, "barcode", "ingredient", null);
        assertFalse(food.isBlank());
    }
}
