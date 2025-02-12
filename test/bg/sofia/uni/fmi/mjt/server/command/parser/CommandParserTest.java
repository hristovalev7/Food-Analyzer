package bg.sofia.uni.fmi.mjt.server.command.parser;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import bg.sofia.uni.fmi.mjt.server.command.Command;
import bg.sofia.uni.fmi.mjt.server.command.InvalidCommand;
import bg.sofia.uni.fmi.mjt.server.command.Shutdown;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class CommandParserTest {
    private final ServerNIO server = Mockito.mock();
    private final CommandParser commandParser = new CommandParser(server);

    @Test
    void testValidCommandExtraWhiteSpaces() {
        String command = "     stop   ";
        Command actual = commandParser.parse(command);
        assertInstanceOf(Shutdown.class, actual, "A valid command with extra whitespaces is a valid command");
    }

    @Test
    void testInvalidCommandExtraWhiteSpaces() {
        String command = "   invalidcommand   ";
        Command actual = commandParser.parse(command);
        assertInstanceOf(InvalidCommand.class, actual,
            "An invalid command with extra whitespaces should return InvalidCommand");
    }
}
