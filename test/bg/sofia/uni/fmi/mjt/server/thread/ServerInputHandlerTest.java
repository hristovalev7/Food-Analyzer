package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Scanner;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ServerInputHandlerTest {
    private final ServerNIO server = Mockito.mock();
    private final Scanner scanner = Mockito.mock();
    private final ServerInputHandler inputHandler = new ServerInputHandler(server, scanner);

    @Test
    void testStopCommand() {
        when(server.isRunning()).thenReturn(true).thenReturn(false);
        when(scanner.nextLine()).thenReturn("stop");
        doNothing().when(server).stop();
        inputHandler.run();
        verify(server).stop();
    }
}
