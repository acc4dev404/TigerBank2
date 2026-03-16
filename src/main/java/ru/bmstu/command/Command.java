package ru.bmstu.command;

public interface Command {
    void execute();
    String getDescription();
    boolean isExit();
}