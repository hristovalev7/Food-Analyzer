package bg.sofia.uni.fmi.mjt.server.command;

import bg.sofia.uni.fmi.mjt.server.ServerNIO;

public class Shutdown implements Command {
    private final ServerNIO server;

    public Shutdown(ServerNIO server) {
        this.server = server;
    }

    @Override
    public void execute() {
        server.stop();
    }
}
