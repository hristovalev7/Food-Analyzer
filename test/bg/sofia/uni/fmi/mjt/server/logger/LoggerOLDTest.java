package bg.sofia.uni.fmi.mjt.server.logger;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintStream;
import java.io.Writer;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LoggerOLDTest {
    private static final String WRITE_ERROR_MESSAGE = "There was an error writing to the log file";
    private final Writer logFileMock = Mockito.mock();
    private final PrintStream consoleMock = Mockito.mock();
    private final Throwable exceptionMock = Mockito.mock();
    private final String message = "TestMessage";
    private final LoggerOLD loggerOLD = new LoggerOLD(logFileMock, consoleMock);

    @Test
    void testLogMessageLogsInConsoleAndFile() throws IOException {
        doNothing().when(logFileMock).write(anyString());
        doNothing().when(logFileMock).flush();

        loggerOLD.logMessage(message);

        verify(consoleMock).println(message);
        verify(logFileMock).write(anyString());
        verify(logFileMock).flush();
    }

    @Test
    void testLogMessageLogsInConsoleWhenExceptionThrown() throws IOException {
        doThrow(IOException.class).when(logFileMock).write(anyString());
        doNothing().when(logFileMock).flush();

        loggerOLD.logMessage(message);
        verify(consoleMock).println(message);
        verify(consoleMock).println(WRITE_ERROR_MESSAGE);
    }

    @Test
    void testLogExceptionLogsInConsoleAndFile() throws IOException {
        when(exceptionMock.getMessage()).thenReturn(message);
        StackTraceElement[] stackTraceElements = new StackTraceElement[1];
        stackTraceElements[0] = Mockito.mock();
        when(exceptionMock.getStackTrace()).thenReturn(stackTraceElements);
        when(stackTraceElements[0].toString()).thenReturn("StackTraceElement");

        loggerOLD.logException(exceptionMock);

        verify(consoleMock).println(message);
        verify(logFileMock, times(2)).write(anyString());
        verify(logFileMock).write(stackTraceElements[0].toString() + System.lineSeparator());
    }

    @Test
    void testLogExceptionLogsInConsoleWhenExceptionThrown() throws IOException {
        doThrow(IOException.class).when(logFileMock).write(anyString());
        doNothing().when(logFileMock).flush();
        when(exceptionMock.getMessage()).thenReturn(message);

        loggerOLD.logException(exceptionMock);
        verify(consoleMock).println(message);
        verify(consoleMock).println(WRITE_ERROR_MESSAGE);
    }

    @Test
    void testCloseClosesFileStream() throws IOException {
        doNothing().when(logFileMock).close();

        loggerOLD.close();

        verify(logFileMock).close();
    }

    @Test
    void testCloseLogsOnConsoleWhenCloseFails() throws IOException {
        doThrow(IOException.class).when(logFileMock).close();

        loggerOLD.close();

        verify(logFileMock).close();
        verify(consoleMock).println(anyString());
    }
}
