package bg.sofia.uni.fmi.mjt.server.command;

import bg.sofia.uni.fmi.mjt.server.Server;

public class Shutdown implements Command {
    private final Server server;

    public Shutdown(Server server) {
        this.server = server;
    }

    @Override
    public void execute() {
        server.stop();
    }
}
