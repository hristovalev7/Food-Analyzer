package bg.sofia.uni.fmi.mjt.server.thread;

import bg.sofia.uni.fmi.mjt.exception.RequesterException;
import bg.sofia.uni.fmi.mjt.server.logger.Logger;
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
    private final Logger logger;

    public ClientRequestWorker(FoodRepository foodRepository, String request, SelectionKey key, IOWorker ioWorker) {
        this.foodRepository = foodRepository;
        this.request = request;
        this.key = key;
        this.ioWorker = ioWorker;
        this.gson = ioWorker.getGson();
        this.logger = ioWorker.getLogger();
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
            logger.logThrowable(e);
        }
        ioWorker.addResponse(key, response);
    }
}
