package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.OperationType;
import ru.bmstu.facade.CategoryFacade;

import java.util.List;
import java.util.Scanner;

@RequiredArgsConstructor
public class ManageCategoriesCommand implements Command {

    private final CategoryFacade categoryFacade;
    private final Scanner scanner;

    @Override
    public void execute() {
        while (true) {
            System.out.println("\n════ УПРАВЛЕНИЕ КАТЕГОРИЯМИ ════");
            System.out.println("1. Создать категорию");
            System.out.println("2. Показать все категории");
            System.out.println("3. Показать категории доходов");
            System.out.println("4. Показать категории расходов");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = readInt();

            switch (choice) {
                case 1 -> createCategory();
                case 2 -> showAllCategories();
                case 3 -> showCategoriesByType(OperationType.INCOME);
                case 4 -> showCategoriesByType(OperationType.EXPENSE);
                case 0 -> { return; }
                default -> System.out.println("❌ Неверный выбор");
            }
        }
    }

    private void createCategory() {
        System.out.println("\n════ СОЗДАНИЕ КАТЕГОРИИ ════");
        System.out.println("1. Доход");
        System.out.println("2. Расход");
        System.out.print("Выберите тип: ");

        int typeChoice = readInt();
        OperationType type = typeChoice == 1 ? OperationType.INCOME : OperationType.EXPENSE;

        System.out.print("Введите название категории: ");
        String name = scanner.nextLine();

        Category category = categoryFacade.createCategory(type, name);
        System.out.println("✅ Категория создана! ID: " + category.getId());
    }

    private void showAllCategories() {
        List<Category> categories = categoryFacade.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("Нет созданных категорий");
            return;
        }

        System.out.println("\n════ ВСЕ КАТЕГОРИИ: ════");
        categories.forEach(cat ->
                System.out.printf("  • %s (%s)%n", cat.getName(), cat.getType()));
    }

    private void showCategoriesByType(OperationType type) {
        List<Category> categories = categoryFacade.getCategoriesByType(type);
        if (categories.isEmpty()) {
            System.out.println("Нет категорий типа " + type);
            return;
        }

        System.out.println("\n════ КАТЕГОРИИ " + (type == OperationType.INCOME ? "ДОХОДОВ" : "РАСХОДОВ") + ": ════");
        categories.forEach(cat -> System.out.println("  • " + cat.getName()));
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public String getDescription() {
        return "Управление категориями";
    }

    @Override
    public boolean isExit() {
        return false;
    }
}