package bg.sofia.uni.fmi.mjt.server.logger;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

public class Logger {
    private static final Path LOG_DIRECTORY = Paths.get("logs");
    private static final String SUFFIX = ".log";

    private final Path logPath;
    private BufferedWriter writer;

    public Logger() {
        String fileName = LocalDateTime.now().toString().replaceAll(":", "-");
        this.logPath = Path.of(LOG_DIRECTORY.toString(), fileName + SUFFIX);
        try {
            open(logPath);
        } catch (IOException e) {
            System.out.println("There was an error opening the log file: " + logPath);
            this.writer = null;
        }
    }

    private void open(Path path) throws IOException {
        if (Files.exists(path)) {
            throw new IOException("Logging file already exists: " + path);
        }
        Files.createDirectories(path.getParent());
        this.writer = Files.newBufferedWriter(logPath, StandardCharsets.UTF_8);
    }

    public void log(String message, Throwable throwable) {
        System.out.println(message);
        System.out.println(throwable.getMessage());
        log(throwable);
    }

    public void log(String message) {
        if (writer == null) {
            return;
        }
        System.out.println(message);
        write(message);
    }

    private synchronized void write(String message) {
        try {
            writer.write(LocalDateTime.now() + ": " + message + System.lineSeparator());
            writer.flush();
        } catch (IOException e) {
            System.out.println("There was an error writing to the log file: " + logPath);
        }
    }

    public void log(Throwable throwable) {
        if (writer == null) {
            return;
        }
        System.out.println(throwable.getMessage());
        write(throwable);
    }

    private synchronized void write(Throwable throwable) {
        try {
            writer.write(LocalDateTime.now() + ": " + throwable.getMessage() + System.lineSeparator());
            writeStackTrace(throwable);
            writer.flush();
        } catch (IOException e) {
            System.out.println("There was an error writing the log file: " + logPath);
        }
    }

    private void writeStackTrace(Throwable throwable) throws IOException {
        for (StackTraceElement stackTraceElement : throwable.getStackTrace()) {
            writer.write(stackTraceElement.toString() + System.lineSeparator());
        }
    }

    public void close() {
        if (writer == null) {
            return;
        }

        try {
            writer.close();
        } catch (IOException e) {
            System.out.println("There was an error closing the log file: " + logPath + ": " + e.getMessage());
        }
    }
}
