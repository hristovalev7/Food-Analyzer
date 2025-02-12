package bg.sofia.uni.fmi.mjt.server.command;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;

public class ShutdownTest {
    private final ServerNIO server = Mockito.mock();
    private final Shutdown shutdown = new Shutdown(server);

    @Test
    void testShutdown() {
        doNothing().when(server).stop();
        shutdown.execute();
        verify(server).stop();
    }
}
