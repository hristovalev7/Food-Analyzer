package bg.sofia.uni.fmi.mjt.server.logger;

import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Logger implements AutoCloseable {
    private static final int SHUTDOWN_TIMEOUT_SECONDS = 1;
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH-mm-ss");
    public static final Path LOG_DIRECTORY = Path.of("logs");
    public static final String SUFFIX = ".log";
    private static final char LEFT = '[';
    private static final char RIGHT = ']';

    private final PrintWriter writer;
    private final ExecutorService logPool;

    public Logger(PrintWriter writer) {
        this.writer = writer;
        this.logPool = Executors.newSingleThreadExecutor();
    }

    public void logMessage(String message) {
        if (writer == null) {
            return;
        }

        String formattedMessage = formatDate(LocalDateTime.now()) + " " + message;
        System.out.println(formattedMessage);
        logPool.execute(() -> writeToFile(formattedMessage));
    }

    private void writeToFile(String message) {
        writer.write(message);
        writer.println();
        writer.flush();
    }

    public void logThrowable(Throwable throwable) {
        if (writer == null) {
            return;
        }

        String formattedMessage = formatDate(LocalDateTime.now()) + " " + throwable.getMessage();
        System.err.println(formattedMessage);
        logPool.execute(() -> writeToFile(throwable, formattedMessage));
    }

    private void writeToFile(Throwable throwable, String message) {
        writer.write(message);
        writer.println();
        throwable.printStackTrace(new PrintWriter(writer));
        writer.println();
        writer.flush();
    }

    private String formatDate(LocalDateTime dateTime) {
        return LEFT + dateTime.format(DATE_TIME_FORMATTER) + RIGHT;
    }

    @Override
    public void close() {
        logPool.shutdown();

        try {
            if (!logPool.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                logPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            logPool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        if (writer == null) {
            return;
        }

        writer.flush();
        writer.close();
    }
}
