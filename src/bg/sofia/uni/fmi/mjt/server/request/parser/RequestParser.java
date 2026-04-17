package bg.sofia.uni.fmi.mjt.server.request.parser;

import bg.sofia.uni.fmi.mjt.server.request.GetFood;
import bg.sofia.uni.fmi.mjt.server.request.GetFoodByBarcode;
import bg.sofia.uni.fmi.mjt.server.request.GetFoodReport;
import bg.sofia.uni.fmi.mjt.server.request.InvalidRequest;
import bg.sofia.uni.fmi.mjt.server.request.Request;
import com.google.gson.Gson;

public class RequestParser {
    private static final String GET_FOOD = "get-food";
    private static final String GET_FOOD_REPORT = "get-food-report";
    private static final String GET_FOOD_BY_BARCODE = "get-food-by-barcode";

    public static Request parse(String input, Gson gson) {
        String strippedInput = input.strip();
        String request;
        String arguments;

        try {
            int firstSpace = strippedInput.indexOf(' ');
            request = strippedInput.substring(0, firstSpace);
            arguments = strippedInput.substring(firstSpace + 1);
        } catch (IndexOutOfBoundsException e) {
            return new InvalidRequest();
        }

        return switch (request) {
            case GET_FOOD -> new GetFood(arguments, gson);
            case GET_FOOD_REPORT -> handleFoodReport(arguments, gson);
            case GET_FOOD_BY_BARCODE -> new GetFoodByBarcode(arguments, gson);
            default -> new InvalidRequest();
        };
    }

    private static Request handleFoodReport(String arguments, Gson gson) {
        int id;
        try {
            id = Integer.parseInt(arguments);
        } catch (NumberFormatException e) {
            return new InvalidRequest();
        }
        return new GetFoodReport(id, gson);
    }
}
