package ru.bmstu.command;

public class ExitCommand implements Command {

    @Override
    public void execute() {
        System.out.println("\n До свидания!");
    }

    @Override
    public String getDescription() {
        return "Выход";
    }

    @Override
    public boolean isExit() {
        return true;
    }
}