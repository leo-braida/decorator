package com.decorator;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiLoggerDecorator extends LoggerDecorator {
    private static final Pattern STATUS_PATTERN = Pattern.compile("\\[API\\]: (\\d{3})(?!\\d)");

    public ApiLoggerDecorator(Logger logger) {
        super(logger);
    }

    @Override
    public String getOrigin() {
        return "API";
    }

    @Override
    public String summarize() {
        String header = super.summarize();
        String logContent = logger.readLog();

        int successCount = 0;
        int errorCount = 0;
        int forbiddenCount = 0;

        Matcher matcher = STATUS_PATTERN.matcher(logContent);
        while (matcher.find()) {
            String status = matcher.group(1);
            switch (status) {
                case "200" -> successCount++;
                case "400" -> errorCount++;
                case "403" -> forbiddenCount++;
            }
        }

        return header +
                "API ENTRIES:\n" +
                "SUCCESS CALLS (200): " + successCount + "\n" +
                "ERROR CALLS (400): " + errorCount + "\n" +
                "FORBIDDEN CALLS (403): " + forbiddenCount + "\n\n";
    }
}
