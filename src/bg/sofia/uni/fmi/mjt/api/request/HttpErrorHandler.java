package bg.sofia.uni.fmi.mjt.api.request;

import java.net.HttpURLConnection;

public class HttpErrorHandler {
    private HttpErrorHandler() {
    }

    public static void handle(int code, String message) {
        if (code == HttpURLConnection.HTTP_OK) {
            return;
        }
    }
}
