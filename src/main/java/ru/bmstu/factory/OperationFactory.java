package ru.bmstu.factory;

import org.springframework.stereotype.Component;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Реализация фабрики для создания объектов операций.
 * Содержит валидацию входных данных перед созданием объекта.
 */
@Component
public class OperationFactory implements DomainFactory {

    /**
     * Создает новый банковский счет.
     *
     * @param name название счета
     * @return никогда не возвращает (всегда исключение)
     * @throws UnsupportedOperationException всегда - нужно использовать BankAccountFactory
     */
    @Override
    public BankAccount createBankAccount(String name) {
        throw new UnsupportedOperationException("OperationFactory не создает счета");
    }

    /**
     * Создает новую категорию.
     *
     * @param type тип категории
     * @param name название категории
     * @return никогда не возвращает (всегда исключение)
     * @throws UnsupportedOperationException всегда - нужно использовать CategoryFactory
     */
    @Override
    public Category createCategory(OperationType type, String name) {
        throw new UnsupportedOperationException("OperationFactory не создает категории");
    }

    /**
     * Создает новую операцию с полной валидацией всех параметров.
     * Проверяет тип операции, наличие счета, положительность суммы.
     *
     * @param type тип операции (обязателен)
     * @param accountId ID счета (обязателен)
     * @param categoryId ID категории (может быть null)
     * @param amount сумма (должна быть положительной)
     * @param date дата (если null, подставляется текущая)
     * @param description описание (если null, подставляется пустая строка)
     * @return новый объект Operation
     * @throws IllegalArgumentException если нарушены условия валидации
     */
    @Override
    public Operation createOperation(OperationType type, UUID accountId, UUID categoryId,
                                     BigDecimal amount, LocalDate date, String description) {
        if (type == null) {
            throw new IllegalArgumentException("Тип операции должен быть указан");
        }
        if (accountId == null) {
            throw new IllegalArgumentException("Счет должен быть указан");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (date == null) {
            date = LocalDate.now();
        }
        return new Operation(type, accountId, categoryId, amount, date,
                description != null ? description : "");
    }
}