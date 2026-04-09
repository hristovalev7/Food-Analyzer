package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.server.request.parser.RequestParser;

public class ClientRequestWorker implements Runnable {
    private final String clientInput;

    public ClientRequestWorker(String clientInput) {
        this.clientInput = clientInput;
    }

    @Override
    public void run() {
    }
}
