package bg.sofia.uni.fmi.mjt.json;

import bg.sofia.uni.fmi.mjt.api.response.Nutrient;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;

public class NutrientDeserializer implements JsonDeserializer<Nutrient> {
    @Override
    public Nutrient deserialize(JsonElement json, Type type, JsonDeserializationContext context)
        throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();

        if (jsonObject.has("nutrient")) {
            return deserializeResponseById(jsonObject);
        }
        return deserializeResponseByName(jsonObject);
    }

    private Nutrient deserializeResponseById(JsonObject nutrientListEntry) {
        JsonObject nutrient = nutrientListEntry.get("nutrient").getAsJsonObject();
        String name = nutrient.get("name").getAsString();
        String unitName = nutrient.get("unitName").getAsString();

        Double amount = null;
        if (nutrientListEntry.has("amount")) {
            amount = nutrientListEntry.get("amount").getAsDouble();
        }

        int nutrientId = nutrient.get("id").getAsInt();

        return new Nutrient(name, unitName, amount, nutrientId);
    }

    private Nutrient deserializeResponseByName(JsonObject nutrientListEntry) {
        String name = nutrientListEntry.get("nutrientName").getAsString();
        String unitName = nutrientListEntry.get("unitName").getAsString();
        double value = nutrientListEntry.get("value").getAsDouble();
        int nutrientId = nutrientListEntry.get("nutrientId").getAsInt();
        return new Nutrient(name, unitName, value, nutrientId);
    }
}
