package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.facade.AnalyticsFacade;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

@RequiredArgsConstructor
public class ShowAnalyticsCommand implements Command {

    private final AnalyticsFacade analyticsFacade;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    public void execute() {
        System.out.println("\n════ АНАЛИТИКА ════");
        System.out.println("Выберите период:");
        System.out.println("1. Текущий месяц");
        System.out.println("2. Прошлый месяц");
        System.out.println("3. Текущий год");
        System.out.println("4. Произвольный период");
        System.out.print("Ваш выбор: ");

        int choice = readInt();
        LocalDate now = LocalDate.now();
        LocalDate start, end;

        switch (choice) {
            case 1 -> {
                start = now.withDayOfMonth(1);
                end = now;
            }
            case 2 -> {
                start = now.minusMonths(1).withDayOfMonth(1);
                end = now.withDayOfMonth(1).minusDays(1);
            }
            case 3 -> {
                start = now.withDayOfYear(1);
                end = now;
            }
            case 4 -> {
                System.out.print("Начальная дата (ДД.ММ.ГГГГ): ");
                start = parseDate(scanner.nextLine());
                if (start == null) return;
                System.out.print("Конечная дата (ДД.ММ.ГГГГ): ");
                end = parseDate(scanner.nextLine());
                if (end == null) return;
            }
            default -> {
                System.out.println("❌ Неверный выбор");
                return;
            }
        }

        analyticsFacade.printAnalytics(start, end);
    }

    @Override
    public String getDescription() {
        return "Аналитика";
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