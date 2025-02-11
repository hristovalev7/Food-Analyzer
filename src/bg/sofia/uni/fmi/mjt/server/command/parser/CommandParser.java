package bg.sofia.uni.fmi.mjt.server.command.parser;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import bg.sofia.uni.fmi.mjt.server.command.Command;
import bg.sofia.uni.fmi.mjt.server.command.InvalidCommand;
import bg.sofia.uni.fmi.mjt.server.command.Shutdown;

public class CommandParser {
    private static final String STOP_COMMAND = "stop";
    private final ServerNIO server;

    public CommandParser(ServerNIO server) {
        this.server = server;
    }

    public Command parse(String input) {
        String command = input
            .strip()
            .toLowerCase()
            .replaceAll("\\s+", " ");

        return switch (command) {
            case STOP_COMMAND -> new Shutdown(server);
            default -> new InvalidCommand();
        };
    }
}
