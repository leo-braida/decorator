package com.decorator;

public abstract class LoggerDecorator implements Logger {
    protected Logger logger;

    public LoggerDecorator(Logger logger) {
        this.logger = logger;
    }

    public abstract String getOrigin();

    @Override
    public String readLog() {
        return logger.readLog();
    }

    @Override
    public boolean writeLog(String origin, String msg) {
        return logger.writeLog(origin, msg);
    }

    public String summarize() {
        if (logger instanceof LoggerDecorator) {
            return ((LoggerDecorator) logger).summarize();
        }
        return "LOG SUMMARY:\n\n";
    }
}
