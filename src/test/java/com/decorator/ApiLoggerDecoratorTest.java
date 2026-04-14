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
@DisplayName("ApiLoggerDecorator Tests")
class ApiLoggerDecoratorTest {

    @Mock
    private Logger mockLogger;

    private ApiLoggerDecorator apiLoggerDecorator;
    private MemoryLogger memoryLogger;

    @BeforeEach
    void setUp() {
        when(mockLogger.readLog()).thenReturn("");
        apiLoggerDecorator = new ApiLoggerDecorator(mockLogger);
        memoryLogger = new MemoryLogger();
    }

    @Test
    @DisplayName("getOrigin() returns API")
    void getOriginReturnsApi() {
        assertEquals("API", apiLoggerDecorator.getOrigin());
    }

    @Test
    @DisplayName("writeLog() delegates to wrapped logger")
    void writeLogDelegatesToWrappedLogger() {
        when(mockLogger.writeLog("API", "message")).thenReturn(true);
        boolean result = apiLoggerDecorator.writeLog("API", "message");

        assertTrue(result);
        verify(mockLogger).writeLog("API", "message");
    }

    @Test
    @DisplayName("readLog() delegates to wrapped logger")
    void readLogDelegatesToWrappedLogger() {
        when(mockLogger.readLog()).thenReturn("test log");
        String result = apiLoggerDecorator.readLog();

        assertEquals("test log", result);
        verify(mockLogger).readLog();
    }


    @Test
    @DisplayName("summarize() returns header and zero calls for empty log")
    void summarizeWithEmptyLogReturnsHeaderAndZeros() {
        MemoryLogger memLogger = new MemoryLogger();
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memLogger);

        String expectedResult = "LOG SUMMARY:\n\n" +
                "API ENTRIES:\n" +
                "SUCCESS CALLS (200): 0\n" +
                "ERROR CALLS (400): 0\n" +
                "FORBIDDEN CALLS (403): 0\n\n";

        String result = decorator.summarize();
        assertEquals(expectedResult, result);
    }

    @Test
    @DisplayName("summarize() returns header with zero counts when no API logs")
    void summarizeWithNoApiLogsReturnsHeaderWithZeroCounts() {
        memoryLogger.writeLog("ERROR", "DB - some error");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String expectedResult = "LOG SUMMARY:\n\n" +
                "API ENTRIES:\n" +
                "SUCCESS CALLS (200): 0\n" +
                "ERROR CALLS (400): 0\n" +
                "FORBIDDEN CALLS (403): 0\n\n";

        String result = decorator.summarize();

        assertEquals(expectedResult, result);
    }

    @Test
    @DisplayName("summarize() counts HTTP 200 status codes")
    void summarizeCountsHttp200StatusCodes() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("API", "200 - GET /posts");
        memoryLogger.writeLog("API", "400 - POST /users");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("SUCCESS CALLS (200): 2"));
    }

    @Test
    @DisplayName("summarize() counts HTTP 400 status codes")
    void summarizeCountsHttp400StatusCodes() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("API", "400 - POST /users");
        memoryLogger.writeLog("API", "400 - PUT /users");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("ERROR CALLS (400): 2"));
    }

    @Test
    @DisplayName("summarize() counts HTTP 403 status codes")
    void summarizeCountsHttp403StatusCodes() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("API", "403 - DELETE /admin");
        memoryLogger.writeLog("API", "403 - PUT /admin");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("FORBIDDEN CALLS (403): 2"));
    }

    @Test
    @DisplayName("summarize() handles mixed HTTP status codes")
    void summarizeHandlesMixedHttpStatusCodes() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("API", "400 - POST /users");
        memoryLogger.writeLog("API", "403 - DELETE /admin");
        memoryLogger.writeLog("API", "200 - GET /posts");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("SUCCESS CALLS (200): 2"));
        assertTrue(result.contains("ERROR CALLS (400): 1"));
        assertTrue(result.contains("FORBIDDEN CALLS (403): 1"));
    }

    @Test
    @DisplayName("summarize() only counts API origin entries")
    void summarizeOnlyCountsApiOriginEntries() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("ERROR", "200 - Some error message");
        memoryLogger.writeLog("API", "200 - GET /posts");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String expectedResult = "LOG SUMMARY:\n\n" +
                "API ENTRIES:\n" +
                "SUCCESS CALLS (200): 2\n" +
                "ERROR CALLS (400): 0\n" +
                "FORBIDDEN CALLS (403): 0\n\n";

        String result = decorator.summarize();
        assertEquals(expectedResult, result);
    }

    @Test
    @DisplayName("summarize() ignores status codes in middle of message")
    void summarizeIgnoresStatusCodesInMiddleOfMessage() {
        memoryLogger.writeLog("API", "200 - GET /users");
        memoryLogger.writeLog("API", "GET /endpoint returned 400 status");
        ApiLoggerDecorator decorator = new ApiLoggerDecorator(memoryLogger);

        String result = decorator.summarize();

        assertTrue(result.contains("SUCCESS CALLS (200): 1"));
        assertTrue(result.contains("ERROR CALLS (400): 0"));
    }
}
