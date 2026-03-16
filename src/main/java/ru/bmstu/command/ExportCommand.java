package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.facade.OperationFacade;
import ru.bmstu.importer.DataImporter;

import java.util.Scanner;

@RequiredArgsConstructor
public class ExportCommand implements Command {

    private final OperationFacade operationFacade;
    private final DataImporter jsonImporter;
    private final DataImporter yamlImporter;
    private final DataImporter csvImporter;
    private final Scanner scanner;

    @Override
    public void execute() {
        System.out.println("\n════ ЭКСПОРТ ════");
        System.out.println("1. JSON");
        System.out.println("2. YAML");
        System.out.println("3. CSV");
        System.out.print("Выберите формат: ");

        int choice = readInt();
        DataImporter importer = switch (choice) {
            case 1 -> jsonImporter;
            case 2 -> yamlImporter;
            case 3 -> csvImporter;
            default -> {
                System.out.println("❌ Неверный выбор");
                yield null;
            }
        };

        if (importer == null) return;

        System.out.print("Имя файла (без расширения): ");
        String filename = scanner.nextLine();
        String fullPath = filename + getExtension(choice);

        try {
            importer.exportData(operationFacade.getAllOperations(), fullPath);
            System.out.println("✅ Экспорт завершен в файл: " + fullPath);
        } catch (Exception e) {
            System.out.println("❌ Ошибка: " + e.getMessage());
        }
    }

    private String getExtension(int choice) {
        return switch (choice) {
            case 1 -> ".json";
            case 2 -> ".yaml";
            case 3 -> ".csv";
            default -> "";
        };
    }

    @Override
    public String getDescription() {
        return "Экспорт данных";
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