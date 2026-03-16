package ru.bmstu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.Operation;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FinancialServiceTest {

    private BankAccountFacade accountFacade;
    private CategoryFacade categoryFacade;
    private OperationFacade operationFacade;
    private InMemoryBankAccountRepository accountRepo;
    private InMemoryCategoryRepository categoryRepo;
    private InMemoryOperationRepository operationRepo;

    @BeforeEach
    void setUp() {
        accountRepo = new InMemoryBankAccountRepository();
        categoryRepo = new InMemoryCategoryRepository();
        operationRepo = new InMemoryOperationRepository();

        var bankAccountFactory = new BankAccountFactory();
        var categoryFactory = new CategoryFactory();
        var operationFactory = new OperationFactory();

        accountFacade = new BankAccountFacade(accountRepo, bankAccountFactory);
        categoryFacade = new CategoryFacade(categoryRepo, categoryFactory);
        operationFacade = new OperationFacade(operationRepo, accountRepo, categoryRepo, operationFactory);
    }

    @Test
    void shouldCreateAccount() {
        BankAccount account = accountFacade.createAccount("Тестовый счет");

        assertNotNull(account);
        assertNotNull(account.getId());
        assertEquals("Тестовый счет", account.getName());
        assertEquals(BigDecimal.ZERO, account.getBalance());
        assertTrue(accountRepo.findById(account.getId()).isPresent());
    }

    @Test
    void shouldCreateCategory() {
        Category category = categoryFacade.createCategory(OperationType.INCOME, "Зарплата");

        assertNotNull(category);
        assertNotNull(category.getId());
        assertEquals(OperationType.INCOME, category.getType());
        assertEquals("Зарплата", category.getName());
        assertTrue(categoryRepo.findById(category.getId()).isPresent());
    }

    @Test
    void shouldAddIncomeOperation() {
        BankAccount account = accountFacade.createAccount("Счет");
        Category category = categoryFacade.createCategory(OperationType.INCOME, "Зарплата");

        Operation operation = operationFacade.addOperation(
                OperationType.INCOME,
                account.getId(),
                category.getId(),
                new BigDecimal("50000"),
                LocalDate.now(),
                "Зарплата за март"
        );

        assertNotNull(operation);
        assertEquals(OperationType.INCOME, operation.getType());
        assertEquals(account.getId(), operation.getAccountId());
        assertEquals(category.getId(), operation.getCategoryId());
        assertEquals(new BigDecimal("50000"), operation.getAmount());

        BankAccount updatedAccount = accountFacade.getAccount(account.getId());
        assertEquals(new BigDecimal("50000"), updatedAccount.getBalance());
        assertTrue(operationRepo.findById(operation.getId()).isPresent());
    }

    @Test
    void shouldAddExpenseOperation() {
        BankAccount account = accountFacade.createAccount("Счет");
        Category category = categoryFacade.createCategory(OperationType.EXPENSE, "Продукты");

        operationFacade.addOperation(
                OperationType.INCOME,
                account.getId(),
                null,
                new BigDecimal("50000"),
                LocalDate.now(),
                "Доход"
        );

        Operation operation = operationFacade.addOperation(
                OperationType.EXPENSE,
                account.getId(),
                category.getId(),
                new BigDecimal("3000"),
                LocalDate.now(),
                "Продукты в Пятерочке"
        );

        assertNotNull(operation);
        assertEquals(OperationType.EXPENSE, operation.getType());

        BankAccount updatedAccount = accountFacade.getAccount(account.getId());
        assertEquals(new BigDecimal("47000"), updatedAccount.getBalance());
    }

    @Test
    void shouldCalculateNetIncome() {
        BankAccount account = accountFacade.createAccount("Счет");

        operationFacade.addOperation(
                OperationType.INCOME, account.getId(), null,
                new BigDecimal("50000"), LocalDate.now(), "Доход 1"
        );
        operationFacade.addOperation(
                OperationType.INCOME, account.getId(), null,
                new BigDecimal("30000"), LocalDate.now(), "Доход 2"
        );
        operationFacade.addOperation(
                OperationType.EXPENSE, account.getId(), null,
                new BigDecimal("20000"), LocalDate.now(), "Расход"
        );

        BigDecimal netIncome = operationFacade.getAllOperations().stream()
                .map(op -> op.getType() == OperationType.INCOME ? op.getAmount() : op.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(new BigDecimal("60000"), netIncome);
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        UUID nonExistentId = UUID.randomUUID();

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            accountFacade.getAccount(nonExistentId);
        });

        assertTrue(exception.getMessage().contains("Счет не найден"));
    }
}