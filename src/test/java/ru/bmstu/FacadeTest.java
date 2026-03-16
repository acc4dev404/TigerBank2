package ru.bmstu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.OperationType;
import ru.bmstu.factory.BankAccountFactory;
import ru.bmstu.factory.CategoryFactory;
import ru.bmstu.factory.OperationFactory;
import ru.bmstu.facade.AnalyticsFacade;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;
import ru.bmstu.repository.implementation.InMemoryBankAccountRepository;
import ru.bmstu.repository.implementation.InMemoryCategoryRepository;
import ru.bmstu.repository.implementation.InMemoryOperationRepository;
import ru.bmstu.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FacadeTest {

    private BankAccountFacade accountFacade;
    private CategoryFacade categoryFacade;
    private OperationFacade operationFacade;
    private AnalyticsFacade analyticsFacade;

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

        var analyticsService = new AnalyticsService(operationRepo, categoryRepo);
        analyticsFacade = new AnalyticsFacade(analyticsService);
    }

    @Test
    void bankAccountFacadeShouldManageAccounts() {

        BankAccount account = accountFacade.createAccount("Test");
        assertNotNull(account);

        BankAccount found = accountFacade.getAccount(account.getId());
        assertEquals(account.getId(), found.getId());

        List<BankAccount> accounts = accountFacade.getAllAccounts();
        assertEquals(1, accounts.size());

        accountFacade.deleteAccount(account.getId());
        assertThrows(IllegalArgumentException.class, () -> accountFacade.getAccount(account.getId()));
    }

    @Test
    void categoryFacadeShouldManageCategories() {

        Category category = categoryFacade.createCategory(OperationType.INCOME, "Salary");
        assertNotNull(category);

        Category found = categoryFacade.getCategory(category.getId());
        assertEquals(category.getId(), found.getId());

        var incomeCategories = categoryFacade.getCategoriesByType(OperationType.INCOME);
        assertEquals(1, incomeCategories.size());

        String name = categoryFacade.getCategoryName(category.getId());
        assertEquals("Salary", name);

        categoryFacade.deleteCategory(category.getId());
        assertThrows(IllegalArgumentException.class, () -> categoryFacade.getCategory(category.getId()));
    }

    @Test
    void operationFacadeShouldManageOperations() {
        BankAccount account = accountFacade.createAccount("Test");
        Category category = categoryFacade.createCategory(OperationType.INCOME, "Salary");

        var operation = operationFacade.addOperation(
                OperationType.INCOME,
                account.getId(),
                category.getId(),
                new BigDecimal("1000"),
                LocalDate.now(),
                "Test"
        );
        assertNotNull(operation);

        List<ru.bmstu.domain.Operation> operations = operationFacade.getAllOperations();
        assertEquals(1, operations.size());

        var accountOps = operationFacade.getOperationsByAccount(account.getId());
        assertEquals(1, accountOps.size());

        operationFacade.deleteOperation(operation.getId());
        assertTrue(operationFacade.getOperationsByAccount(account.getId()).isEmpty());
    }

    @Test
    void analyticsFacadeShouldProvideAnalytics() {
        BankAccount account = accountFacade.createAccount("Test");
        Category salary = categoryFacade.createCategory(OperationType.INCOME, "Salary");
        Category food = categoryFacade.createCategory(OperationType.EXPENSE, "Food");

        operationFacade.addOperation(
                OperationType.INCOME, account.getId(), salary.getId(),
                new BigDecimal("50000"), LocalDate.now(), "Salary"
        );
        operationFacade.addOperation(
                OperationType.EXPENSE, account.getId(), food.getId(),
                new BigDecimal("10000"), LocalDate.now(), "Food"
        );

        LocalDate start = LocalDate.now().minusDays(1);
        LocalDate end = LocalDate.now().plusDays(1);

        var incomes = analyticsFacade.getIncomeByCategory(start, end);
        var expenses = analyticsFacade.getExpenseByCategory(start, end);
        var netIncome = analyticsFacade.getNetIncome(start, end);

        assertEquals(1, incomes.size());
        assertEquals(1, expenses.size());
        assertEquals(new BigDecimal("40000"), netIncome);
    }
}