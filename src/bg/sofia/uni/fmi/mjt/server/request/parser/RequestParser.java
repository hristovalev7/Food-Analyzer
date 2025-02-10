package bg.sofia.uni.fmi.mjt.server.request.parser;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.server.request.GetFood;
import bg.sofia.uni.fmi.mjt.server.request.GetFoodByBarcode;
import bg.sofia.uni.fmi.mjt.server.request.GetFoodReport;
import bg.sofia.uni.fmi.mjt.server.request.InvalidRequest;
import bg.sofia.uni.fmi.mjt.server.request.Request;

public class RequestParser {
    private static final String GET_FOOD = "get-food";
    private static final String GET_FOOD_REPORT = "get-food-report";
    private static final String GET_FOOD_BY_BARCODE = "get-food-by-barcode";

    private final Requester requester;

    public RequestParser(Requester requester) {
        this.requester = requester;
    }

    public Request parse(String input) {
        String strippedInput = input.strip();
        //TODO: edge cases for no ' ', null, empty, etc.
        int firstSpace = strippedInput.indexOf(' ');
        String request = strippedInput.substring(0, firstSpace);
        String arguments = strippedInput.substring(firstSpace + 1);

        //TODO: edge cases arguments is not a parasble int, etc.
        return switch (request) {
            case GET_FOOD -> new GetFood(arguments, requester);
            case GET_FOOD_REPORT -> new GetFoodReport(Integer.parseInt(arguments), requester);
            case GET_FOOD_BY_BARCODE -> new GetFoodByBarcode(arguments, requester);
            default -> new InvalidRequest(input);
        };
    }
}
