package ru.bmstu;

import org.junit.jupiter.api.Test;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.factory.BankAccountFactory;
import ru.bmstu.factory.CategoryFactory;
import ru.bmstu.factory.OperationFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {

    private final BankAccountFactory bankAccountFactory = new BankAccountFactory();
    private final CategoryFactory categoryFactory = new CategoryFactory();
    private final OperationFactory operationFactory = new OperationFactory();

    @Test
    void bankAccountFactoryShouldCreateValidAccount() {
        BankAccount account = bankAccountFactory.createBankAccount("Основной счет");

        assertNotNull(account);
        assertNotNull(account.getId());
        assertEquals("Основной счет", account.getName());
        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    @Test
    void bankAccountFactoryShouldThrowExceptionOnEmptyName() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            bankAccountFactory.createBankAccount("");
        });
        assertTrue(exception.getMessage().contains("не может быть пустым"));
    }

    @Test
    void categoryFactoryShouldCreateValidCategory() {
        Category category = categoryFactory.createCategory(OperationType.INCOME, "Зарплата");

        assertNotNull(category);
        assertNotNull(category.getId());
        assertEquals(OperationType.INCOME, category.getType());
        assertEquals("Зарплата", category.getName());
    }

    @Test
    void categoryFactoryShouldThrowExceptionOnNullType() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            categoryFactory.createCategory(null, "Зарплата");
        });
        assertTrue(exception.getMessage().contains("Тип категории должен быть указан"));
    }

    @Test
    void operationFactoryShouldCreateValidOperation() {
        UUID accountId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        LocalDate date = LocalDate.now();

        Operation operation = operationFactory.createOperation(
                OperationType.INCOME,
                accountId,
                categoryId,
                new BigDecimal("1000"),
                date,
                "Тестовая операция"
        );

        assertNotNull(operation);
        assertNotNull(operation.getId());
        assertEquals(OperationType.INCOME, operation.getType());
        assertEquals(accountId, operation.getAccountId());
        assertEquals(categoryId, operation.getCategoryId());
        assertEquals(new BigDecimal("1000"), operation.getAmount());
        assertEquals(date, operation.getDate());
        assertEquals("Тестовая операция", operation.getDescription());
    }

    @Test
    void operationFactoryShouldThrowExceptionOnNullAccountId() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            operationFactory.createOperation(
                    OperationType.INCOME,
                    null,
                    UUID.randomUUID(),
                    new BigDecimal("1000"),
                    LocalDate.now(),
                    "Тест"
            );
        });
        assertTrue(exception.getMessage().contains("Счет должен быть указан"));
    }

    @Test
    void operationFactoryShouldThrowExceptionOnNegativeAmount() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            operationFactory.createOperation(
                    OperationType.INCOME,
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new BigDecimal("-100"),
                    LocalDate.now(),
                    "Тест"
            );
        });
        assertTrue(exception.getMessage().contains("Сумма должна быть положительной"));
    }
}