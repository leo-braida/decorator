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
@DisplayName("LoggerDecorator Tests")
class LoggerDecoratorTest {

    @Mock
    private Logger mockLogger;

    private TestLoggerDecorator decorator;

    static class TestLoggerDecorator extends LoggerDecorator {
        TestLoggerDecorator(Logger logger) {
            super(logger);
        }

        @Override
        public String getOrigin() {
            return "TEST";
        }
    }

    @BeforeEach
    void setUp() {
        when(mockLogger.readLog()).thenReturn("");
        decorator = new TestLoggerDecorator(mockLogger);
    }

    @Test
    @DisplayName("readLog() delegates to wrapped logger")
    void readLogDelegatesToWrappedLogger() {
        when(mockLogger.readLog()).thenReturn("existing log");
        String result = decorator.readLog();

        assertEquals("existing log", result);
        verify(mockLogger).readLog();
    }

    @Test
    @DisplayName("writeLog() delegates to wrapped logger")
    void writeLogDelegatesToWrappedLogger() {
        when(mockLogger.writeLog("TEST", "message")).thenReturn(true);
        boolean result = decorator.writeLog("TEST", "message");

        assertTrue(result);
        verify(mockLogger).writeLog("TEST", "message");
    }

    @Test
    @DisplayName("summarize() returns header when wrapped logger isn't instance of LoggerDecorator")
    void summarizeWhenWrappedLoggerIsMemoryLoggerReturnsHeader() {
        MemoryLogger memoryLogger = new MemoryLogger();
        TestLoggerDecorator decoratorOnMemory = new TestLoggerDecorator(memoryLogger);

        String result = decoratorOnMemory.summarize();

        assertEquals("LOG SUMMARY:\n\n", result);
    }

    @Test
    @DisplayName("summarize() delegates to wrapped LoggerDecorator")
    void summarizeWhenWrappedLoggerIsDecoratorDelegates() {
        MemoryLogger baseLogger = new MemoryLogger();
        TestLoggerDecorator innerDecorator = new TestLoggerDecorator(baseLogger);
        TestLoggerDecorator outerDecorator = new TestLoggerDecorator(innerDecorator);
        String result = outerDecorator.summarize();

        assertEquals("LOG SUMMARY:\n\n", result);
    }

    @Test
    @DisplayName("summarize() chain returns header only once")
    void summarizeChainReturnsHeaderOnlyOnce() {
        MemoryLogger memoryLogger = new MemoryLogger();
        TestLoggerDecorator innerDecorator = new TestLoggerDecorator(memoryLogger);
        TestLoggerDecorator outerDecorator = new TestLoggerDecorator(innerDecorator);

        String result = outerDecorator.summarize();

        assertEquals("LOG SUMMARY:\n\n", result);
    }

    @Test
    @DisplayName("Decorator chain readLog propagates to base")
    void decoratorChainReadLogPropagatesToBase() {
        MemoryLogger baseLogger = new MemoryLogger();
        baseLogger.writeLog("ORIGIN", "message");
        TestLoggerDecorator decorator = new TestLoggerDecorator(baseLogger);

        String result = decorator.readLog();

        assertTrue(result.contains("[ORIGIN]: message"));
    }

    @Test
    @DisplayName("Decorator chain writeLog propagates to base")
    void decoratorChainWriteLogPropagatesToBase() {
        MemoryLogger baseLogger = new MemoryLogger();
        TestLoggerDecorator decorator = new TestLoggerDecorator(baseLogger);

        decorator.writeLog("NEW", "message");

        assertTrue(baseLogger.readLog().contains("[NEW]: message"));
    }

    @Test
    @DisplayName("summarize() respects decorator chain")
    void summarizeRespectsDecoratorChain() {
        MemoryLogger baseLogger = new MemoryLogger();
        ErrorLoggerDecorator errorDecorator = new ErrorLoggerDecorator(baseLogger);
        ApiLoggerDecorator apiDecorator = new ApiLoggerDecorator(errorDecorator);
        apiDecorator.writeLog("API", "200 - GET /users");
        apiDecorator.writeLog("API", "400 - POST /users");
        apiDecorator.writeLog("API", "400 - POST /users");
        apiDecorator.writeLog("API", "403 - DELETE /users/1");
        apiDecorator.writeLog("API", "403 - DELETE /users/1");
        apiDecorator.writeLog("API", "403 - DELETE /users/1");
        apiDecorator.writeLog("ERROR", "DB - Connection error");
        apiDecorator.writeLog("ERROR", "DB - Connection error");
        apiDecorator.writeLog("ERROR", "NETWORK - Timeout");

        String expectedResult = "LOG SUMMARY:\n\n" +
                "ERROR ENTRIES:\n" +
                "MOST ERRORS: DB\n" +
                "FEWER ERRORS: NETWORK\n\n" +
                "API ENTRIES:\n" +
                "SUCCESS CALLS (200): 1\n" +
                "ERROR CALLS (400): 2\n" +
                "FORBIDDEN CALLS (403): 3\n\n";

        String result = apiDecorator.summarize();
        assertEquals(expectedResult, result);
    }
}
