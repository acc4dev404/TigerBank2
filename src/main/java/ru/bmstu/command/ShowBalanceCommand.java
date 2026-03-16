package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.facade.BankAccountFacade;

import java.util.UUID;

@RequiredArgsConstructor
public class ShowBalanceCommand implements Command {

    private final BankAccountFacade accountFacade;
    private final UUID accountId;

    @Override
    public void execute() {
        System.out.println("\n════ БАЛАНС ════");
        System.out.println(accountFacade.getAccountSummary(accountId));
    }

    @Override
    public String getDescription() {
        return "Показать баланс";
    }

    @Override
    public boolean isExit() {
        return false;
    }
}