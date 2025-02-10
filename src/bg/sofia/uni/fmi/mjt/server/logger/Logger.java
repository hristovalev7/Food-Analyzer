package bg.sofia.uni.fmi.mjt.server.logger;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;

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

    public void log(String message) {
        if (writer == null) {
            return;
        }
        write(message);
    }

    private synchronized void write(String message) {
        try {
            writer.write(LocalDateTime.now() + ": " + message);
            writer.newLine();
            writer.flush();

            System.out.println(message);
        } catch (IOException e) {
            System.out.println("There was an error writing to the log file: " + logPath);
        }
    }

    public void log(Throwable throwable) {
        if (writer == null) {
            return;
        }
        write(throwable);
    }

    private synchronized void write(Throwable throwable) {
        try {
            writer.write(LocalDateTime.now() + ": " + throwable.getMessage());
            writer.newLine();
            writer.write(Arrays.toString(throwable.getStackTrace()));
            writer.flush();

            System.out.println(throwable.getMessage());
        } catch (IOException e) {
            System.out.println("There was an error writing the log file: " + logPath);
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
