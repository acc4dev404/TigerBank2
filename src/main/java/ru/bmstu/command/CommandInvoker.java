package ru.bmstu.command;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class CommandInvoker {

    private final Map<Integer, Command> commands = new HashMap<>();

    public void registerCommand(int key, Command command) {
        commands.put(key, command);
    }

    public void executeCommand(int key) {
        Command command = commands.get(key);
        if (command != null) {
            command.execute();
        } else {
            System.out.println("❌ Неверная команда");
        }
    }

    public void printMenu() {
        System.out.println("\n════ ГЛАВНОЕ МЕНЮ ════");
        commands.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry ->
                        System.out.println(entry.getKey() + ". " + entry.getValue().getDescription())
                );
        System.out.print("Выберите действие: ");
    }

    public boolean isExitCommand(int key) {
        Command command = commands.get(key);
        return command != null && command.isExit();
    }
}