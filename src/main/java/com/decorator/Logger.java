package com.decorator;

public interface Logger {
    String readLog();
    boolean writeLog(String origin, String msg);
}
