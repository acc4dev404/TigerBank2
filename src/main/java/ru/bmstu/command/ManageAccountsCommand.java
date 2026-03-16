package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.facade.BankAccountFacade;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import java.util.function.Consumer;

@RequiredArgsConstructor
public class ManageAccountsCommand implements Command {

    private final BankAccountFacade accountFacade;
    private final Scanner scanner;
    private final Consumer<UUID> onAccountSwitch;

    @Override
    public void execute() {
        while (true) {
            System.out.println("\n════ УПРАВЛЕНИЕ СЧЕТАМИ ════");
            System.out.println("1. Создать новый счет");
            System.out.println("2. Переключить текущий счет");
            System.out.println("3. Показать все счета");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = readInt();

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> switchAccount();
                case 3 -> showAllAccounts();
                // TODO: case 4 -> editAccount();
                // TODO: case 5 -> deleteAccount();
                case 0 -> { return; }
                default -> System.out.println("❌ Неверный выбор");
            }
        }
    }

    private void createAccount() {
        System.out.print("Введите название счета: ");
        String name = scanner.nextLine();
        BankAccount account = accountFacade.createAccount(name);
        System.out.println("✅ Счет создан! ID: " + account.getId());
    }

    private void switchAccount() {
        List<BankAccount> accounts = accountFacade.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("❌ Нет доступных счетов");
            return;
        }

        System.out.println("\n════ Доступные счета: ════");
        for (int i = 0; i < accounts.size(); i++) {
            BankAccount acc = accounts.get(i);
            System.out.printf("  %d. %s (баланс: %s)%n",
                    i + 1, acc.getName(), formatAmount(acc.getBalance()));
        }

        System.out.print("Выберите счет (1-" + accounts.size() + "): ");
        int index = readInt() - 1;

        if (index >= 0 && index < accounts.size()) {
            onAccountSwitch.accept(accounts.get(index).getId());
            System.out.println("✅ Текущий счет изменен");
        } else {
            System.out.println("❌ Неверный выбор");
        }
    }

    private void showAllAccounts() {
        List<BankAccount> accounts = accountFacade.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("Нет созданных счетов");
            return;
        }

        System.out.println("\n════ ВСЕ СЧЕТА: ════");
        accounts.forEach(acc ->
                System.out.printf("  • %s - %s%n", acc.getName(), formatAmount(acc.getBalance())));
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

    @Override
    public String getDescription() {
        return "Управление счетами";
    }

    @Override
    public boolean isExit() {
        return false;
    }
}