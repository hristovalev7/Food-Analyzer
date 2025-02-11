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
        String request;
        String arguments;

        try {
            int firstSpace = strippedInput.indexOf(' ');
            request = strippedInput.substring(0, firstSpace);
            arguments = strippedInput.substring(firstSpace + 1);
        } catch (IndexOutOfBoundsException e) {
            //TODO: log this
            return new InvalidRequest();
        }

        //TODO; think of something for the parseInt error
        return switch (request) {
            case GET_FOOD -> new GetFood(arguments, requester);
            case GET_FOOD_REPORT -> handleFoodReport(arguments);
            case GET_FOOD_BY_BARCODE -> new GetFoodByBarcode(arguments, requester);
            default -> new InvalidRequest();
        };
    }

    private Request handleFoodReport(String arguments) {
        int id;
        try {
            id = Integer.parseInt(arguments);
        } catch (NumberFormatException e) {
            return new InvalidRequest();
        }
        return new GetFoodReport(id, requester);
    }
}
