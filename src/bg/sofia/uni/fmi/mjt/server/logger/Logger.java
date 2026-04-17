package bg.sofia.uni.fmi.mjt.server.logger;

import java.io.IOException;
import java.io.PrintStream;
import java.io.Writer;
import java.time.LocalDateTime;

public class Logger {
    private static final String WRITE_ERROR_MESSAGE = "There was an error writing to the log file";
    private final Writer logFile;
    private final PrintStream output;

    public Logger(Writer logFile, PrintStream output) {
        this.logFile = logFile;
        this.output = output;
    }

    public void logMessage(String message) {
        output.println(message);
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
            output.println(WRITE_ERROR_MESSAGE);
        }
    }

    public void logException(Throwable throwable) {
        output.println(throwable.getMessage());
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
            output.println(WRITE_ERROR_MESSAGE);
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
            output.println("There was an error closing the log file" + e.getMessage());
        }
    }
}
