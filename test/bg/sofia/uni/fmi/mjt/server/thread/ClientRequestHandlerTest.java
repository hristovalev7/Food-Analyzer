package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.api.request.HttpRequester;
import bg.sofia.uni.fmi.mjt.api.response.Food;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClientRequestHandlerTest {
    private final Selector selector = Mockito.mock();
    private final SelectionKey selectionKey = Mockito.mock();
    private final HttpRequester requester = Mockito.mock();
    private final Logger logger = Mockito.mock();
    private ByteBuffer buffer;
    private ClientRequestHandler clientRequestHandler;

    private static final Food FOOD = new Food("WATER", 1, "1234567890", "WATER", List.of());
    private static final String EMPTY_RESPONSE = "[]";
    private static final String FOOD_JSON =
        "{\"description\":\"WATER\",\"fdcId\":1,\"gtinUpc\":\"1234567890\",\"ingredients\":\"WATER\",\"foodNutrients\":[]}";
    private static final String EXPECTED_RESPONSE = "[" + FOOD_JSON + "]";

    void setUp(int size) {
        buffer = ByteBuffer.allocate(size);
        when(selectionKey.attachment()).thenReturn(buffer);
        clientRequestHandler = new ClientRequestHandler(selector, selectionKey, requester, logger);
    }

    @Test
    void testBufferOverflow() {
        setUp(36);
        buffer.put("get-food water".getBytes());
        doNothing().when(logger).logMessage(anyString());
        when(requester.findByKeywords(anyString())).thenReturn(List.of(FOOD, FOOD));
        when(selectionKey.interestOps(SelectionKey.OP_WRITE)).thenReturn(null);
        when(selector.wakeup()).thenReturn(null);
        clientRequestHandler.run();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String response = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(EMPTY_RESPONSE + System.lineSeparator(), response,
            EMPTY_RESPONSE + "should be returned when the buffer overflows");
    }

    @Test
    void testClientInputGetFood() {
        setUp(1024);
        buffer.put("get-food water".getBytes());
        doNothing().when(logger).logMessage(anyString());
        when(requester.findByKeywords(anyString())).thenReturn(List.of(FOOD));
        when(selectionKey.interestOps(SelectionKey.OP_WRITE)).thenReturn(null);
        when(selector.wakeup()).thenReturn(null);
        clientRequestHandler.run();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String response = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(EXPECTED_RESPONSE + System.lineSeparator(), response,
            "A json list with all foods that match should be returned");
    }

    @Test
    void testClientInputGetFoodByBarcode() {
        setUp(1024);
        buffer.put("get-food-by-barcode 1234".getBytes());
        doNothing().when(logger).logMessage(anyString());
        when(requester.findByBarcode(anyString())).thenReturn(FOOD);
        when(selectionKey.interestOps(SelectionKey.OP_WRITE)).thenReturn(null);
        when(selector.wakeup()).thenReturn(null);
        clientRequestHandler.run();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String response = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(EXPECTED_RESPONSE + System.lineSeparator(), response,
            "A json list containing the food with the given barcode should be returned");
    }

    @Test
    void testClientInputGetFoodByNonExistingBarcode() {
        setUp(1024);
        buffer.put("get-food-by-barcode 1234".getBytes());
        doNothing().when(logger).logMessage(anyString());
        when(requester.findByBarcode(anyString())).thenReturn(null);
        when(selectionKey.interestOps(SelectionKey.OP_WRITE)).thenReturn(null);
        when(selector.wakeup()).thenReturn(null);
        clientRequestHandler.run();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String response = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(EMPTY_RESPONSE + System.lineSeparator(), response,
            "An empty json list should be returned when the barcode isn't cached");
    }

    @Test
    void testClientInputGetFoodReport() {
        setUp(1024);
        buffer.put("get-food-report 1234".getBytes());
        doNothing().when(logger).logMessage(anyString());
        when(requester.findById(anyInt())).thenReturn(FOOD);
        when(selectionKey.interestOps(SelectionKey.OP_WRITE)).thenReturn(null);
        when(selector.wakeup()).thenReturn(null);
        clientRequestHandler.run();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String response = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(EXPECTED_RESPONSE + System.lineSeparator(), response,
            "A json list containing the food with the given id should be returned");
    }

    @Test
    void testClientInputGetFoodReportNonExistingId() {
        setUp(1024);
        buffer.put("get-food-report 1234".getBytes());
        doNothing().when(logger).logMessage(anyString());
        when(requester.findById(anyInt())).thenReturn(null);
        when(selectionKey.interestOps(SelectionKey.OP_WRITE)).thenReturn(null);
        when(selector.wakeup()).thenReturn(null);
        clientRequestHandler.run();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String response = new String(bytes, StandardCharsets.UTF_8);
        assertEquals(EMPTY_RESPONSE + System.lineSeparator(), response,
            "An empty json list should be returned when the given id isn't cached");
    }
}