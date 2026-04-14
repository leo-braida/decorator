package com.decorator;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ErrorLoggerDecorator extends LoggerDecorator {
    private static final Pattern ERROR_PATTERN = Pattern.compile("\\[ERROR\\]: (\\S+) -");

    public ErrorLoggerDecorator(Logger logger) {
        super(logger);
    }

    @Override
    public String getOrigin() {
        return "ERROR";
    }

    @Override
    public String summarize() {
        String header = super.summarize();
        String logContent = logger.readLog();

        Map<String, Integer> errorSources = new HashMap<>();
        Matcher matcher = ERROR_PATTERN.matcher(logContent);
        while (matcher.find()) {
            String source = matcher.group(1);
            errorSources.merge(source, 1, Integer::sum);
        }

        String mostErrors = "";
        String fewerErrors = "";

        if (!errorSources.isEmpty()) {
            int maxCount = 0;
            int minCount = Integer.MAX_VALUE;

            for (Map.Entry<String, Integer> entry : errorSources.entrySet()) {
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    mostErrors = entry.getKey();
                }
                if (entry.getValue() < minCount) {
                    minCount = entry.getValue();
                    fewerErrors = entry.getKey();
                }
            }
        }

        return header +
                "ERROR ENTRIES:\n" +
                "MOST ERRORS: " + mostErrors + "\n" +
                "FEWER ERRORS: " + fewerErrors + "\n\n";
    }
}
