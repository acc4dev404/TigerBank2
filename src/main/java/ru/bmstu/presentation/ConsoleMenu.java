package ru.bmstu.presentation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.bmstu.command.*;
import ru.bmstu.facade.*;
import ru.bmstu.importer.CsvDataImporter;
import ru.bmstu.importer.JsonDataImporter;
import ru.bmstu.importer.YamlDataImporter;

import java.util.Scanner;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsoleMenu implements CommandLineRunner {

    private final BankAccountFacade bankAccountFacade;
    private final CategoryFacade categoryFacade;
    private final OperationFacade operationFacade;
    private final AnalyticsFacade analyticsFacade;
    private final JsonDataImporter jsonImporter;
    private final YamlDataImporter yamlImporter;
    private final CsvDataImporter csvImporter;

    private final Scanner scanner = new Scanner(System.in);
    private CommandInvoker commandInvoker;
    private UUID currentAccountId;

    @Override
    public void run(String... args) {
        printWelcomeMessage();
        initializeData();
        initializeCommands();
        mainLoop();
    }

    private void printWelcomeMessage() {
        System.out.println("""
            ╔═════════════════════════════════════════════════╗
            ║                   ТИГРБАНК                      ║
            ║         Система учета личных финансов           ║
            ║              Московский зоопарк                 ║
            ╚═════════════════════════════════════════════════╝
            """);
    }

    private void initializeData() {
        var accounts = bankAccountFacade.getAllAccounts();
        if (accounts.isEmpty()) {
            var account = bankAccountFacade.createAccount("Основной счет");
            currentAccountId = account.getId();
            createDefaultCategories();
        } else {
            currentAccountId = accounts.get(0).getId();
        }
    }

    private void createDefaultCategories() {
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.INCOME, "Зарплата");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.INCOME, "Фриланс");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.INCOME, "Инвестиции");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.INCOME, "Подарки");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.EXPENSE, "Продукты");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.EXPENSE, "Транспорт");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.EXPENSE, "Кафе и рестораны");
        categoryFacade.createCategory(ru.bmstu.domain.OperationType.EXPENSE, "ЖКХ");
    }

    private void initializeCommands() {
        commandInvoker = new CommandInvoker();

        commandInvoker.registerCommand(1, new AddIncomeCommand(
                operationFacade, categoryFacade, scanner, currentAccountId));

        commandInvoker.registerCommand(2, new AddExpenseCommand(
                operationFacade, categoryFacade, scanner, currentAccountId));

        commandInvoker.registerCommand(3, new ShowBalanceCommand(
                bankAccountFacade, currentAccountId));

        commandInvoker.registerCommand(4, new ShowAnalyticsCommand(
                analyticsFacade, scanner));

        commandInvoker.registerCommand(5, new ManageCategoriesCommand(
                categoryFacade, scanner));

        commandInvoker.registerCommand(6, new ManageAccountsCommand(
                bankAccountFacade, scanner, id -> currentAccountId = id));

        commandInvoker.registerCommand(7, new RecalculateBalanceCommand(
                operationFacade, bankAccountFacade, currentAccountId));

        commandInvoker.registerCommand(8, new ExportCommand(
                operationFacade, jsonImporter, yamlImporter, csvImporter, scanner));

        commandInvoker.registerCommand(9, new ImportCommand(
                jsonImporter, yamlImporter, csvImporter, scanner));

        commandInvoker.registerCommand(10, new ShowAllOperationsCommand(
                operationFacade, categoryFacade));

        commandInvoker.registerCommand(0, new ExitCommand());
    }

    private void mainLoop() {
        while (true) {
            var account = bankAccountFacade.getAccount(currentAccountId);
            System.out.println("\nТекущий счет: " + account.getName() +
                    " | Баланс: " + formatAmount(account.getBalance()));

            commandInvoker.printMenu();

            int choice = readInt();

            try {
                commandInvoker.executeCommand(choice);
                if (commandInvoker.isExitCommand(choice)) {
                    break;
                }
            } catch (Exception e) {
                System.err.println("❌ Ошибка: " + e.getMessage());
                log.error("Command execution error", e);
            }
        }
    }

    private String formatAmount(java.math.BigDecimal amount) {
        return String.format("%,.2f ₽", amount);
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}