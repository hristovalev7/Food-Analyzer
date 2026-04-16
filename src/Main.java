import bg.sofia.uni.fmi.mjt.server.Server;

public class Main {
    public static void main(String[] args) {
//        ServerNIO server = new ServerNIO();
//        server.start();

        Server server = new Server();
        server.start();
    }
}
