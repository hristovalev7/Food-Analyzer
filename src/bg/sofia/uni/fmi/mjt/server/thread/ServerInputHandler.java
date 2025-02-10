package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;
import bg.sofia.uni.fmi.mjt.server.command.Command;
import bg.sofia.uni.fmi.mjt.server.command.parser.CommandParser;

import java.util.Scanner;

public class ServerInputHandler implements Runnable {
    private final ServerNIO server;

    public ServerInputHandler(ServerNIO server) {
        this.server = server;
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        while (server.isRunning()) {
            String line = scanner.nextLine();
            CommandParser commandParser = new CommandParser(server);
            Command command = commandParser.parse(line);
            command.execute();
        }
        scanner.close();
    }
}
