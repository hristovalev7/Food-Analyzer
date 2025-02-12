package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import bg.sofia.uni.fmi.mjt.server.command.Command;
import bg.sofia.uni.fmi.mjt.server.command.parser.CommandParser;

import java.util.Scanner;

public class ServerInputHandler implements Runnable {
    private final ServerNIO server;
    private final Scanner scanner;

    public ServerInputHandler(ServerNIO server, Scanner scanner) {
        this.server = server;
        this.scanner = scanner;
    }

    @Override
    public void run() {
        while (server.isRunning()) {
            String line = scanner.nextLine();
            CommandParser commandParser = new CommandParser(server);
            Command command = commandParser.parse(line);
            command.execute();
        }
    }
}
