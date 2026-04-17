package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.exception.RequesterException;
import bg.sofia.uni.fmi.mjt.server.repository.FoodRepository;
import bg.sofia.uni.fmi.mjt.server.request.InvalidRequest;
import bg.sofia.uni.fmi.mjt.server.request.Request;
import bg.sofia.uni.fmi.mjt.server.request.parser.RequestParser;
import com.google.gson.Gson;

import java.nio.channels.SelectionKey;

public class ClientRequestWorker implements Runnable {
    private final FoodRepository foodRepository;
    private final String request;
    private final SelectionKey key;
    private final IOWorker ioWorker;
    private final Gson gson;

    public ClientRequestWorker(FoodRepository foodRepository, String request, SelectionKey key, IOWorker ioWorker, Gson gson) {
        this.foodRepository = foodRepository;
        this.request = request;
        this.key = key;
        this.ioWorker = ioWorker;
        this.gson = gson;
    }

    @Override
    public void run() {
        Request request = RequestParser.parse(this.request, gson);
        String response;
        try {
            response = request.request(foodRepository);
        } catch (RequesterException e) {
            request = new InvalidRequest();
            response = request.request(null);
            //log
        }
        ioWorker.addResponse(key, response);
    }
}
