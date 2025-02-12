package bg.sofia.uni.fmi.mjt.api.response;

import java.util.List;

public record Food(String description, int fdcId, String gtinUpc, List<Nutrient> foodNutrients) {
    public boolean isBlank() {
        return gtinUpc == null && foodNutrients == null && description == null && fdcId == 0;
    }
}
