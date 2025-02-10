import bg.sofia.uni.fmi.mjt.server.ServerNIO;

public class Main {
    public static void main(String[] args) {
        ServerNIO server = new ServerNIO();
        server.start();
    }
}
