package com.decorator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ErrorLoggerDecorator Tests")
class ErrorLoggerDecoratorTest {

    @Mock
    private Logger mockLogger;

    private ErrorLoggerDecorator errorLoggerDecorator;
    private MemoryLogger memoryLogger;

    @BeforeEach
    void setUp() {
        when(mockLogger.readLog()).thenReturn("");
        errorLoggerDecorator = new ErrorLoggerDecorator(mockLogger);
        memoryLogger = new MemoryLogger();
    }

    @Test
    @DisplayName("getOrigin() returns ERROR")
    void getOriginReturnsError() {
        assertEquals("ERROR", errorLoggerDecorator.getOrigin());
    }

    @Test
    @DisplayName("writeLog() delegates to wrapped logger")
    void writeLogDelegatesToWrappedLogger() {
        when(mockLogger.writeLog("ERROR", "message")).thenReturn(true);
        boolean result = errorLoggerDecorator.writeLog("ERROR", "message");

        assertTrue(result);
        verify(mockLogger).writeLog("ERROR", "message");
    }

    @Test
    @DisplayName("readLog() delegates to wrapped logger")
    void readLogDelegatesToWrappedLogger() {
        when(mockLogger.readLog()).thenReturn("test log");
        String result = errorLoggerDecorator.readLog();

        assertEquals("test log", result);
    }

    @Test
    @DisplayName("summarize() returns header for empty log")
    void summarizeWithEmptyLogReturnsHeader() {
        MemoryLogger memLogger = new MemoryLogger();
        ErrorLoggerDecorator decorator = new ErrorLoggerDecorator(memLogger);

        String expectedResult = "LOG SUMMARY:\n\n" +
                "ERROR ENTRIES:\n" +
                "MOST ERRORS: \n" +
                "FEWER ERRORS: \n\n";

        String result = decorator.summarize();
        assertEquals(expectedResult, result);
    }

    @Test
    @DisplayName("summarize() identifies source of errors from ERROR entries")
    void summarizeIdentifiesErrorSourceFromEntries() {
        memoryLogger.writeLog("ERROR", "DB - Connection failed");
        memoryLogger.writeLog("ERROR", "DB - Connection failed");
        memoryLogger.writeLog("ERROR", "NETWORK - Timeout");
        ErrorLoggerDecorator decorator = new ErrorLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("MOST ERRORS: DB"));
        assertTrue(result.contains("FEWER ERRORS: NETWORK"));
    }

    @Test
    @DisplayName("summarize() handles single error source")
    void summarizeHandlesSingleErrorSource() {
        memoryLogger.writeLog("ERROR", "DB - Error 1");
        memoryLogger.writeLog("ERROR", "DB - Error 2");
        memoryLogger.writeLog("ERROR", "DB - Error 3");
        ErrorLoggerDecorator decorator = new ErrorLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("MOST ERRORS: DB"));
        assertTrue(result.contains("FEWER ERRORS: DB"));
    }

    @Test
    @DisplayName("summarize() ignores non-ERROR origin entries")
    void summarizeIgnoresNonErrorOriginEntries() {
        memoryLogger.writeLog("API", "NETWORK - Timeout");
        memoryLogger.writeLog("ERROR", "DB - Connection failed");
        memoryLogger.writeLog("ERROR", "DB - Query error");
        ErrorLoggerDecorator decorator = new ErrorLoggerDecorator(memoryLogger);

        String expectedResult = "LOG SUMMARY:\n\n" +
                "ERROR ENTRIES:\n" +
                "MOST ERRORS: DB\n" +
                "FEWER ERRORS: DB\n\n";

        String result = decorator.summarize();
        assertEquals(expectedResult, result);
    }
}
