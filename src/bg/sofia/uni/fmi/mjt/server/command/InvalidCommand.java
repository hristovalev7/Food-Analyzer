package bg.sofia.uni.fmi.mjt.server.command;

public class InvalidCommand implements Command {
    @Override
    public void execute() {
        System.out.println("Invalid command");
    }
}
