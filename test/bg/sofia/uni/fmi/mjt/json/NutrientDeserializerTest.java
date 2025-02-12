package bg.sofia.uni.fmi.mjt.json;

import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NutrientDeserializerTest {
    private static final Nutrient EXPECTED_NUTRIENT = new Nutrient("Protein", "g", 6.67, 1);
    private final Gson gson = new GsonBuilder()
        .registerTypeAdapter(Nutrient.class, new NutrientDeserializer())
        .create();
    private static final Food EXPECTED_FOOD =
        new Food("description", 1, "123456890", null, List.of(EXPECTED_NUTRIENT));
    private static final String ID_RESPONSE =
        "{\"fdcId\":1,\"description\":\"description\",\"gtinUpc\":\"123456890\",\"foodNutrients\":" +
            "[{\"type\":\"FoodNutrient\",\"nutrient\":" +
            "{\"id\":1,\"number\":\"1\",\"name\":\"Protein\",\"rank\":1,\"unitName\":\"g\"}," +
            "\"foodNutrientDerivation\":{\"id\":70,\"code\":\"LCCS\"," +
            "\"description\":\"Calculated from value per serving size measure\"},\"id\":25532010,\"amount\":6.67}]}";
    private static final String QUERY_RESPONSE =
        "{\"fdcId\":1,\"description\":\"description\",\"gtinUpc\":\"123456890\",\"foodNutrients\":" +
            "[{\"nutrientId\":1,\"nutrientName\":\"Protein\",\"nutrientNumber\":\"203\",\"unitName\":\"g\"," +
            "\"derivationCode\":\"LCCS\",\"derivationDescription\":\"Calculated from value per serving size measure\"," +
            "\"derivationId\":70,\"value\":6.67,\"foodNutrientSourceId\":9,\"foodNutrientSourceCode\":\"12\"," +
            "\"foodNutrientSourceDescription\":\"Manufacturer's analytical; partial documentation\",\"rank\":600," +
            "\"indentLevel\":1,\"foodNutrientId\":25532010}]}";

    @Test
    void testDeserializeIdResponse() {
        Food actual = gson.fromJson(ID_RESPONSE, Food.class);
        assertEquals(EXPECTED_FOOD, actual,
            "Gson needs to be able to deserialize when the nutrient id and unitName are in a nested json object");
    }

    @Test
    void testDeserializeQueryResponse() {
        Food actual = gson.fromJson(QUERY_RESPONSE, Food.class);
        assertEquals(EXPECTED_FOOD, actual,
            "Gson needs to be able to deserialize when the nutrient id and unitName are not in a nested json object");
    }
}
