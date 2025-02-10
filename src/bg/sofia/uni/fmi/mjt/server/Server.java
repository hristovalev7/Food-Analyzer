package bg.sofia.uni.fmi.mjt.server;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.server.thread.ClientHandler;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.http.HttpClient;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final int SERVER_PORT = 7777;
    private static final String SERVER_HOST = "localhost";

    private boolean running;
    private final Requester requester;
    private final ExecutorService taskExecutor;
    private final ExecutorService inputExecutor;

    public Server() {
        running = false;
        requester = new Requester(getApi(), HttpClient.newHttpClient());
        taskExecutor = Executors.newCachedThreadPool();
        inputExecutor = Executors.newSingleThreadExecutor();
    }

    private String getApi() {
        String api = System.getenv("FOOD_API_KEY");
        if (api == null) {
            //TODO: change with a custom exception
            throw new IllegalStateException("FOOD_API_KEY is not set");
        }
        return api;
    }

    public void start() {
        running = true;
//        InputHandler inputHandler = new InputHandler(this);
//        inputExecutor.execute(inputHandler);
        ServerSocket serverSocket;
        try {
            serverSocket = new ServerSocket(SERVER_PORT);
            acceptConnections(serverSocket);
        } catch (IOException e) {
            e.printStackTrace();
            //TODO: Starting the server failed (unrecoverable)
        } finally {
            shutdown();
        }
    }

    private void acceptConnections(ServerSocket serverSocket) {
        while (running) {
            Socket client = acceptClient(serverSocket);
            ClientHandler clientHandler = new ClientHandler(this, client, requester);

            taskExecutor.execute(clientHandler);
        }
    }

    private Socket acceptClient(ServerSocket serverSocket) {
        Socket client;

        try {
            client = serverSocket.accept();
        } catch (IOException e) {
            //TODO: log this don't throw an exception (recoverable)
            throw new UncheckedIOException("Could not accept client connection", e);
        }

        return client;
    }

    private void shutdown() {
        taskExecutor.shutdown();
        inputExecutor.shutdown();
    }

    public void stop() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }
}
