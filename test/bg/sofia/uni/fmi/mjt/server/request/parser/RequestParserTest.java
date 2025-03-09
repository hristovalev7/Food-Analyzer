package bg.sofia.uni.fmi.mjt.server.request.parser;

import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import bg.sofia.uni.fmi.mjt.server.request.GetFood;
import bg.sofia.uni.fmi.mjt.server.request.GetFoodByBarcode;
import bg.sofia.uni.fmi.mjt.server.request.GetFoodReport;
import bg.sofia.uni.fmi.mjt.server.request.InvalidRequest;
import bg.sofia.uni.fmi.mjt.server.request.Request;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;

public class RequestParserTest {
    private final Logger logger = Mockito.mock();
    private final HttpRequester requester = Mockito.mock();

    private final RequestParser requestParser = new RequestParser(requester, logger);

    @Test
    void testInvalidRequestNoArg() {
        doNothing().when(logger).logMessage(anyString());
        Request actual = requestParser.parse("invalidcommand");
        assertInstanceOf(InvalidRequest.class, actual,
            "When the user request doesnt match any of the expected ones InvalidRequest should be returned");
    }

    @Test
    void testInvalidRequestWithArg() {
        doNothing().when(logger).logMessage(anyString());
        Request actual = requestParser.parse("invalidcommand arg");
        assertInstanceOf(InvalidRequest.class, actual,
            "When the user request doesnt match any of the expected ones InvalidRequest should be returned");
    }

    @Test
    void testGetFoodRequest() {
        doNothing().when(logger).logMessage(anyString());
        Request actual = requestParser.parse("get-food food");
        assertInstanceOf(GetFood.class, actual, "When the request is get-food GetFood should be returned");
    }

    @Test
    void testGetFoodReportRequest() {
        doNothing().when(logger).logMessage(anyString());
        Request actual = requestParser.parse("get-food-report 3832");
        assertInstanceOf(GetFoodReport.class, actual,
            "When the request is get-food-report GetFoodReport should be returned");
    }

    @Test
    void testGetFoodReportRequestInvalidId() {
        doNothing().when(logger).logMessage(anyString());
        Request actual = requestParser.parse("get-food-report invalidid");
        assertInstanceOf(InvalidRequest.class, actual,
            "When the id provided cannot be parsed, InvalidRequest should be returned");
    }

    @Test
    void testGetFoodByBarcodeRequest() {
        doNothing().when(logger).logMessage(anyString());
        Request actual = requestParser.parse("get-food-by-barcode 923883");
        assertInstanceOf(GetFoodByBarcode.class, actual,
            "When the request is get-food-by-barcode GetFoodByBarcode should be returned");
    }
}
