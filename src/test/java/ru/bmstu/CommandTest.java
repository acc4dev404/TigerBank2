package ru.bmstu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bmstu.command.AddIncomeCommand;
import ru.bmstu.command.ExitCommand;
import ru.bmstu.command.ShowBalanceCommand;
import ru.bmstu.domain.OperationType;
import ru.bmstu.factory.BankAccountFactory;
import ru.bmstu.factory.CategoryFactory;
import ru.bmstu.factory.OperationFactory;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;
import ru.bmstu.repository.implementation.InMemoryBankAccountRepository;
import ru.bmstu.repository.implementation.InMemoryCategoryRepository;
import ru.bmstu.repository.implementation.InMemoryOperationRepository;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {

    private BankAccountFacade accountFacade;
    private CategoryFacade categoryFacade;
    private OperationFacade operationFacade;
    private java.util.UUID accountId;

    @BeforeEach
    void setUp() {
        var accountRepo = new InMemoryBankAccountRepository();
        var categoryRepo = new InMemoryCategoryRepository();
        var operationRepo = new InMemoryOperationRepository();

        var bankAccountFactory = new BankAccountFactory();
        var categoryFactory = new CategoryFactory();
        var operationFactory = new OperationFactory();

        accountFacade = new BankAccountFacade(accountRepo, bankAccountFactory);
        categoryFacade = new CategoryFacade(categoryRepo, categoryFactory);
        operationFacade = new OperationFacade(operationRepo, accountRepo, categoryRepo, operationFactory);

        var account = accountFacade.createAccount("Test");
        accountId = account.getId();
    }

    @Test
    void shouldExecuteAddIncomeCommand() {
        categoryFacade.createCategory(OperationType.INCOME, "Salary");
        String input = "1\n50000\n\nTest income\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));

        var command = new AddIncomeCommand(operationFacade, categoryFacade, scanner, accountId);
        command.execute();

        var operations = operationFacade.getOperationsByAccount(accountId);
        assertEquals(1, operations.size());
        assertEquals(new BigDecimal("50000"), operations.get(0).getAmount());
        assertEquals("Salary", categoryFacade.getCategory(operations.get(0).getCategoryId()).getName());
    }

    @Test
    void shouldExecuteShowBalanceCommand() {
        var command = new ShowBalanceCommand(accountFacade, accountId);
        assertDoesNotThrow(command::execute);
    }

    @Test
    void shouldExecuteExitCommand() {
        var command = new ExitCommand();
        assertTrue(command.isExit());
        assertDoesNotThrow(command::execute);
    }

    @Test
    void shouldHandleInvalidInputInCommand() {
        categoryFacade.createCategory(OperationType.INCOME, "Salary");
        String input = "999\n"; // неверный выбор категории
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));

        var command = new AddIncomeCommand(operationFacade, categoryFacade, scanner, accountId);
        command.execute(); // не должно упасть с исключением

        var operations = operationFacade.getOperationsByAccount(accountId);
        assertEquals(0, operations.size()); // операция не добавлена
    }
}