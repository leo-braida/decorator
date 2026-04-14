package com.decorator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

@DisplayName("MemoryLogger Tests")
class MemoryLoggerTest {

    private MemoryLogger memoryLogger;

    @BeforeEach
    void setUp() {
        memoryLogger = new MemoryLogger();
    }

    @Test
    @DisplayName("readLog() returns empty string when no logs written")
    void readLogWhenNoLogsReturnsEmptyString() {
        String result = memoryLogger.readLog();

        assertEquals("", result);
    }

    @Test
    @DisplayName("writeLog() appends log entry with correct format")
    void writeLogAppendsLogEntryWithCorrectFormat() {
        boolean result = memoryLogger.writeLog("API", "Test message");

        assertTrue(result);
        String log = memoryLogger.readLog();
        assertTrue(log.contains("[API]: Test message"));
    }

    @Test
    @DisplayName("writeLog() prepends timestamp to log entry")
    void writeLogPrependsTimestamp() {
        Instant testTime = Instant.parse("2026-01-01T00:00:00Z");

        try (MockedStatic<Instant> mockInstant = mockStatic(Instant.class)) {
            mockInstant.when(Instant::now).thenReturn(testTime);

            memoryLogger.writeLog("API", "Test message");

            String expectedLog = testTime + " - [API]: Test message";
            String log = memoryLogger.readLog();
            assertEquals(expectedLog, log);
        }

    }

    @Test
    @DisplayName("writeLog() creates new line for each entry")
    void writeLogCreatesNewLineForEachEntry() {
        memoryLogger.writeLog("API", "First message");
        memoryLogger.writeLog("ERROR", "Second message");

        String log = memoryLogger.readLog();
        assertEquals(2, log.split("\n").length);
    }

    @Test
    @DisplayName("writeLog() appends to existing log")
    void writeLogAppendsToExistingLog() {
        memoryLogger.writeLog("API", "First message");
        memoryLogger.writeLog("ERROR", "Second message");

        String log = memoryLogger.readLog();
        assertTrue(log.contains("[API]: First message"));
        assertTrue(log.contains("[ERROR]: Second message"));
    }

    @Test
    @DisplayName("writeLog() returns false when origin is null")
    void writeLogWhenOriginNullReturnsFalse() {
        boolean result = memoryLogger.writeLog(null, "message");

        assertFalse(result);
    }

    @Test
    @DisplayName("writeLog() returns false when message is null")
    void writeLogWhenMessageNullReturnsFalse() {
        boolean result = memoryLogger.writeLog("API", null);

        assertFalse(result);
    }

    @Test
    @DisplayName("writeLog() returns false when message is empty")
    void writeLogWhenMessageEmptyReturnsFalse() {
        boolean result = memoryLogger.writeLog("API", "");

        assertFalse(result);
    }

    @Test
    @DisplayName("Handles multiple log entries correctly")
    void handlesMultipleLogEntries() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("API", "200 - GET /posts");
        memoryLogger.writeLog("ERROR", "DB - Connection failed");

        String log = memoryLogger.readLog();
        String[] entries = log.split("\n");
        assertEquals(3, entries.length);
    }
}
