package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.OperationFacade;

import java.util.UUID;

@RequiredArgsConstructor
public class RecalculateBalanceCommand implements Command {

    private final OperationFacade operationFacade;
    private final BankAccountFacade accountFacade;
    private final UUID accountId;

    @Override
    public void execute() {
        try {
            var operations = operationFacade.getOperationsByAccount(accountId);
            var account = accountFacade.getAccount(accountId);
            account.recalculate(operations);
            System.out.println("✅ Баланс пересчитан. Новый баланс: " + formatAmount(account.getBalance()));
        } catch (Exception e) {
            System.out.println("❌ Ошибка при пересчете: " + e.getMessage());
        }
    }

    private String formatAmount(java.math.BigDecimal amount) {
        return String.format("%,.2f ₽", amount);
    }

    @Override
    public String getDescription() {
        return "Пересчитать баланс";
    }

    @Override
    public boolean isExit() {
        return false;
    }
}