package bg.sofia.uni.fmi.mjt.api.response;

import java.util.List;

public record Food(String description, int fdcId, String gtinUpc, String ingredients, List<Nutrient> foodNutrients) {
    public boolean isBlank() {
        return description == null && fdcId == 0 && gtinUpc == null && ingredients == null && foodNutrients == null;
    }
}
