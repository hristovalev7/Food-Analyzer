package bg.sofia.uni.fmi.mjt.api.response;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FoodTest {
    @Test
    void testWhenAllFieldsNullThenIsBlankReturnsTrue() {
        Food food = new Food(null, 0, null, null, null);
        assertTrue(food.isBlank(),
            "isBlank() needs to return true when description, gtinUpc, ingredients and food nutrients are null and fdcId is 0");
    }

    @Test
    void testWhenOnlyDescriptionIsNullThenIsBlankReturnsFalse() {
        Food food = new Food(null, 1, "", "", List.of());
        assertFalse(food.isBlank(), "isBlank() needs to return false if only description is null");
    }

    @Test
    void testWhenOnlyFdcIdIsZeroThenIsBlankReturnsFalse() {
        Food food = new Food("", 0, "", "", List.of());
        assertFalse(food.isBlank(), "isBlank() needs to return false if only fdcId is 0");
    }

    @Test
    void testWhenOnlyGtinUpcIsNullThenIsBlankReturnsFalse() {
        Food food = new Food("", 1, null, "", List.of());
        assertFalse(food.isBlank(), "isBlank() needs to return false if only gtinUpc is null");
    }

    @Test
    void testWhenOnlyIngredientsIsNullThenIsBlankReturnsFalse() {
        Food food = new Food("", 1, "", null, List.of());
        assertFalse(food.isBlank(), "isBlank() needs to return false if only ingredients is null");
    }

    @Test
    void testWhenOnlyFoodNutrientsIsNullThenIsBlankReturnsFalse() {
        Food food = new Food("", 1, "", "", null);
        assertFalse(food.isBlank(), "isBlank() needs to return false if only foodNutrients is null");
    }
}
