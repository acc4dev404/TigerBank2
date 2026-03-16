package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.domain.Operation;
import ru.bmstu.importer.DataImporter;

import java.util.List;
import java.util.Scanner;

@RequiredArgsConstructor
public class ImportCommand implements Command {

    private final DataImporter jsonImporter;
    private final DataImporter yamlImporter;
    private final DataImporter csvImporter;
    private final Scanner scanner;

    @Override
    public void execute() {
        System.out.println("\n════ ИМПОРТ ════");
        System.out.println("1. JSON");
        System.out.println("2. YAML");
        System.out.println("3. CSV");
        System.out.print("Выберите формат: ");

        int choice = readInt();
        DataImporter importer = switch (choice) {
            case 1 -> jsonImporter;
            case 2 -> yamlImporter;
            case 3 -> csvImporter;
            // TODO: Добавить поддержку XML формата
            // TODO: Добавить поддержку ZIP архива с несколькими файлам
            default -> {
                System.out.println("❌ Неверный выбор");
                yield null;
            }
        };

        if (importer == null) return;

        System.out.print("Имя файла (с расширением): ");
        String filename = scanner.nextLine();

        try {
            importer.importData(filename);
            System.out.println("✅ Импорт завершен");
        } catch (Exception e) {
            System.out.println("❌ Ошибка: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "Импорт данных";
    }

    @Override
    public boolean isExit() {
        return false;
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}