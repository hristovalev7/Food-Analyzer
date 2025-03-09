package bg.sofia.uni.fmi.mjt.server.logger;

import java.io.IOException;
import java.io.PrintStream;
import java.io.Writer;
import java.time.LocalDateTime;

public class Logger {
    private static final String WRITE_ERROR_MESSAGE = "There was an error writing to the log file";
    private final Writer logFile;
    private final PrintStream console;

    public Logger(Writer logFile, PrintStream console) {
        this.logFile = logFile;
        this.console = console;
    }

    public void logMessage(String message) {
        console.println(message);
        if (logFile == null) {
            return;
        }
        write(message);
    }

    private synchronized void write(String message) {
        try {
            logFile.write(LocalDateTime.now() + ": " + message + System.lineSeparator());
            logFile.flush();
        } catch (IOException e) {
            console.println(WRITE_ERROR_MESSAGE);
        }
    }

    public void logException(Throwable throwable) {
        console.println(throwable.getMessage());
        if (logFile == null) {
            return;
        }
        write(throwable);
    }

    private synchronized void write(Throwable throwable) {
        try {
            logFile.write(LocalDateTime.now() + ": " + throwable.getMessage() + System.lineSeparator());
            writeStackTrace(throwable);
            logFile.flush();
        } catch (IOException e) {
            console.println(WRITE_ERROR_MESSAGE);
        }
    }

    private void writeStackTrace(Throwable throwable) throws IOException {
        for (StackTraceElement stackTraceElement : throwable.getStackTrace()) {
            logFile.write(stackTraceElement.toString() + System.lineSeparator());
        }
    }

    public void close() {
        if (logFile == null) {
            return;
        }

        try {
            logFile.close();
        } catch (IOException e) {
            console.println("There was an error closing the log file" + e.getMessage());
        }
    }
}
