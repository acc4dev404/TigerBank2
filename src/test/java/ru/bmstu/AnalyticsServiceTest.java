package ru.bmstu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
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
import ru.bmstu.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    private AnalyticsService analyticsService;
    private OperationFacade operationFacade;
    private CategoryFacade categoryFacade;
    private BankAccount account;
    private Category salaryCategory;
    private Category foodCategory;
    private Category transportCategory;

    @BeforeEach
    void setUp() {
        var accountRepo = new InMemoryBankAccountRepository();
        var categoryRepo = new InMemoryCategoryRepository();
        var operationRepo = new InMemoryOperationRepository();

        var bankAccountFactory = new BankAccountFactory();
        var categoryFactory = new CategoryFactory();
        var operationFactory = new OperationFactory();

        var accountFacade = new BankAccountFacade(accountRepo, bankAccountFactory);
        categoryFacade = new CategoryFacade(categoryRepo, categoryFactory);
        operationFacade = new OperationFacade(operationRepo, accountRepo, categoryRepo, operationFactory);
        analyticsService = new AnalyticsService(operationRepo, categoryRepo);

        account = accountFacade.createAccount("Тестовый счет");
        salaryCategory = categoryFacade.createCategory(OperationType.INCOME, "Зарплата");
        foodCategory = categoryFacade.createCategory(OperationType.EXPENSE, "Продукты");
        transportCategory = categoryFacade.createCategory(OperationType.EXPENSE, "Транспорт");

        // Январские операции
        operationFacade.addOperation(
                OperationType.INCOME, account.getId(), salaryCategory.getId(),
                new BigDecimal("100000"), LocalDate.of(2024, 1, 10), "Зарплата январь"
        );
        operationFacade.addOperation(
                OperationType.EXPENSE, account.getId(), foodCategory.getId(),
                new BigDecimal("15000"), LocalDate.of(2024, 1, 15), "Продукты январь"
        );
        operationFacade.addOperation(
                OperationType.EXPENSE, account.getId(), transportCategory.getId(),
                new BigDecimal("5000"), LocalDate.of(2024, 1, 20), "Транспорт январь"
        );

        // Февральские операции
        operationFacade.addOperation(
                OperationType.INCOME, account.getId(), salaryCategory.getId(),
                new BigDecimal("100000"), LocalDate.of(2024, 2, 10), "Зарплата февраль"
        );
        operationFacade.addOperation(
                OperationType.EXPENSE, account.getId(), foodCategory.getId(),
                new BigDecimal("18000"), LocalDate.of(2024, 2, 15), "Продукты февраль"
        );
    }

    @Test
    void shouldGetIncomeByCategory() {
        Map<String, BigDecimal> incomes = analyticsService.getIncomeByCategory(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31)
        );

        assertNotNull(incomes);
        assertEquals(1, incomes.size());
        assertTrue(incomes.containsKey("Зарплата"));
        assertEquals(new BigDecimal("100000"), incomes.get("Зарплата"));
    }

    @Test
    void shouldGetExpenseByCategory() {
        Map<String, BigDecimal> expenses = analyticsService.getExpenseByCategory(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31)
        );

        assertNotNull(expenses);
        assertEquals(2, expenses.size());
        assertTrue(expenses.containsKey("Продукты"));
        assertTrue(expenses.containsKey("Транспорт"));
        assertEquals(new BigDecimal("15000"), expenses.get("Продукты"));
        assertEquals(new BigDecimal("5000"), expenses.get("Транспорт"));
    }

    @Test
    void shouldGetEmptyMapsForPeriodWithNoOperations() {
        Map<String, BigDecimal> incomes = analyticsService.getIncomeByCategory(
                LocalDate.of(2023, 1, 1),
                LocalDate.of(2023, 12, 31)
        );

        Map<String, BigDecimal> expenses = analyticsService.getExpenseByCategory(
                LocalDate.of(2023, 1, 1),
                LocalDate.of(2023, 12, 31)
        );

        assertTrue(incomes.isEmpty());
        assertTrue(expenses.isEmpty());
    }

    @Test
    void shouldGetDailyBalance() {
        var dailyBalance = analyticsService.getDailyBalance(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31)
        );

        assertNotNull(dailyBalance);
        assertEquals(3, dailyBalance.size());

        assertEquals(new BigDecimal("100000"), dailyBalance.get(LocalDate.of(2024, 1, 10)));
        assertEquals(new BigDecimal("-15000"), dailyBalance.get(LocalDate.of(2024, 1, 15)));
        assertEquals(new BigDecimal("-5000"), dailyBalance.get(LocalDate.of(2024, 1, 20)));
    }

    @Test
    void shouldGetCategorySummary() {
        var summary = analyticsService.getCategorySummary();

        assertNotNull(summary);
        assertEquals(3, summary.size());

        assertEquals(new BigDecimal("200000"), summary.get("Зарплата (INCOME)"));
        assertEquals(new BigDecimal("-33000"), summary.get("Продукты (EXPENSE)"));
        assertEquals(new BigDecimal("-5000"), summary.get("Транспорт (EXPENSE)"));
    }
}