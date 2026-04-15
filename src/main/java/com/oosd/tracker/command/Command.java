package com.oosd.tracker.command;

public interface Command<T> {

    T execute();

    String getCommandType();

    String getPayload();
}
