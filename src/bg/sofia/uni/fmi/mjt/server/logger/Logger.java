package bg.sofia.uni.fmi.mjt.server.logger;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;

public class Logger implements AutoCloseable {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH-mm-ss");
    private static final char LEFT = '[';
    private static final char RIGHT = ']';

    private final PrintWriter writer;
    private final ExecutorService logPool;

    public Logger(PrintWriter writer, ExecutorService logPool) {
        this.writer = writer;
        this.logPool = logPool;
    }

    public void logMessage(String message) {
        String formattedMessage = formatDate(LocalDateTime.now()) + " " + message;
        System.err.println(formattedMessage);
        logPool.execute(() -> writeToFile(formattedMessage));
    }

    private void writeToFile(String message) {
        writer.write(message);
        writer.flush();
    }

    public void logThrowable(Throwable throwable) {
        String formattedMessage = formatDate(LocalDateTime.now()) + " " + throwable.getMessage();
        System.err.println(formattedMessage);
        logPool.execute(() -> writeToFile(throwable, formattedMessage));
    }

    private void writeToFile(Throwable throwable, String message) {
        writer.write(message);
        throwable.printStackTrace(new PrintWriter(writer));
        writer.flush();
    }

    private String formatDate(LocalDateTime dateTime) {
        return LEFT + dateTime.format(DATE_TIME_FORMATTER) + RIGHT;
    }

    @Override
    public void close() {
        writer.flush();
        writer.close();
    }
}
