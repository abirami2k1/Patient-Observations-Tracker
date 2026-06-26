package com.oosd.tracker.command;

public interface Command<T> {

    T execute();

    default void undo() {
        throw new UnsupportedOperationException("Undo not supported");
    }

    String getCommandType();

    String getPayload();
}
