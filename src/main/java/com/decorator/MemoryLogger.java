package com.decorator;

import java.time.Instant;

public class MemoryLogger implements Logger {
    private StringBuilder log = new StringBuilder();

    @Override
    public String readLog() {
        return log.toString();
    }

    @Override
    public boolean writeLog(String origin, String msg) {
        if (origin == null || msg == null || origin.isBlank() || msg.isBlank()) {
            return false;
        }
        if (log.length() > 0) {
            log.append("\n");
        }
        log.append(Instant.now()).append(" - [").append(origin).append("]: ").append(msg);
        return true;
    }
}
