package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.server.Server;
import bg.sofia.uni.fmi.mjt.server.command.Command;
import bg.sofia.uni.fmi.mjt.server.command.parser.CommandParser;

import java.util.Scanner;

public class ServerInputHandler implements Runnable {
    private final Scanner scanner;
    private final Server server;
    private volatile boolean isRunning;

    public ServerInputHandler(Server server, Scanner scanner) {
        this.scanner = scanner;
        this.server = server;
        this.isRunning = false;
    }

    @Override
    public void run() {
        isRunning = true;
        try {
            while (isRunning) {
                String line = scanner.nextLine();
                CommandParser commandParser = new CommandParser(server);
                Command command = commandParser.parse(line);
                command.execute();
            }
        } finally {
            scanner.close();
        }
    }

    public void stop() {
        isRunning = false;
    }
}
