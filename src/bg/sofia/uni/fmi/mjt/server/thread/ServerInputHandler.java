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
        this.isRunning = true;
    }

    @Override
    public void run() {
        try {
            while (isRunning && scanner.hasNextLine()) {
                String line = scanner.nextLine();
                CommandParser commandParser = new CommandParser(server);
                Command command = commandParser.parse(line);
                command.execute();
            }
        } finally {
            scanner.close();
        }

        // the loop ended on EOF because a "shutdown" command would have set isRunning to false already
        if (isRunning) {
            server.stop();
        }
    }

    public void stop() {
        isRunning = false;
    }
}
