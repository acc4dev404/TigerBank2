package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.domain.OperationType;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.UUID;

@RequiredArgsConstructor
public class AddIncomeCommand implements Command {

    private final OperationFacade operationFacade;
    private final CategoryFacade categoryFacade;
    private final Scanner scanner;
    private final UUID accountId;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    public void execute() {
        System.out.println("\n════ ДОБАВЛЕНИЕ ДОХОДА ════");

        var categories = categoryFacade.getCategoriesByType(OperationType.INCOME);
        if (categories.isEmpty()) {
            System.out.println("❌ Нет категорий доходов");
            return;
        }

        System.out.println("Доступные категории:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, categories.get(i).getName());
        }

        System.out.print("Выберите категорию: ");
        int catIndex = readInt() - 1;

        if (catIndex < 0 || catIndex >= categories.size()) {
            System.out.println("❌ Неверный выбор");
            return;
        }

        var category = categories.get(catIndex);

        System.out.print("Введите сумму: ");
        BigDecimal amount;
        try {
            amount = new BigDecimal(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("❌ Неверный формат суммы");
            return;
        }

        System.out.print("Введите дату (ДД.ММ.ГГГГ, Enter - сегодня): ");
        String dateStr = scanner.nextLine();
        LocalDate date = dateStr.isEmpty() ? LocalDate.now() : parseDate(dateStr);
        if (date == null) return;

        System.out.print("Введите описание: ");
        String description = scanner.nextLine();

        operationFacade.addOperation(
                OperationType.INCOME, accountId, category.getId(), amount, date, description
        );

        System.out.println("✅ Доход добавлен");
    }

    @Override
    public String getDescription() {
        return "Добавить доход";
    }

    @Override
    public boolean isExit() {
        return false;
    }

    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, dateFormatter);
        } catch (DateTimeParseException e) {
            System.out.println("❌ Неверный формат даты");
            return null;
        }
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}