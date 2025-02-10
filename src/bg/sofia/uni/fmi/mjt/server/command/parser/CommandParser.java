package bg.sofia.uni.fmi.mjt.server.command.parser;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import bg.sofia.uni.fmi.mjt.server.command.Command;
import bg.sofia.uni.fmi.mjt.server.command.InvalidCommand;
import bg.sofia.uni.fmi.mjt.server.command.Shutdown;

public class CommandParser {
    private static final String STOP_COMMAND = "stop";
    private static final String BACKUP_COMMAND = "backup";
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
            //TODO: implement
            case BACKUP_COMMAND -> throw new UnsupportedOperationException("Not yet implemented");
            default -> new InvalidCommand();
        };
    }
}
