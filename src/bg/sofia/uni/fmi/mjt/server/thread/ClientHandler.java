package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.api.request.Requester;
import bg.sofia.uni.fmi.mjt.server.Server;
import bg.sofia.uni.fmi.mjt.server.request.Request;
import bg.sofia.uni.fmi.mjt.server.request.parser.RequestParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Server server;
    private final Socket client;
    private final Requester requester;

    public ClientHandler(Server server, Socket client, Requester httpClient) {
        this.server = server;
        this.client = client;
        this.requester = httpClient;
    }

    @Override
    public void run() {
        try (PrintWriter output = new PrintWriter(client.getOutputStream(), true);
             BufferedReader input = new BufferedReader(new InputStreamReader(client.getInputStream()))) {

            RequestParser requestParser = new RequestParser(requester);
            String inputLine;
            while (server.isRunning() && (inputLine = input.readLine()) != null) {
                Request request = requestParser.parse(inputLine);
                String response = request.request();
                output.println(response);
            }

        } catch (IOException e) {
            e.printStackTrace();
            //TODO: Logs that there was an I/O error
        } finally {
            closeConnection();
        }
    }

    private void closeConnection() {
        try {
            client.close();
        } catch (IOException e) {
            e.printStackTrace();
            //TODO: log that closing the socket was unsuccessful
        }
    }
}
