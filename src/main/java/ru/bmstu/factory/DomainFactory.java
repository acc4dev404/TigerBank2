package ru.bmstu.factory;

import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface DomainFactory {
    BankAccount createBankAccount(String name);
    Category createCategory(OperationType type, String name);
    Operation createOperation(OperationType type, UUID accountId, UUID categoryId,
                              BigDecimal amount, LocalDate date, String description);
}