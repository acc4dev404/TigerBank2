package ru.bmstu.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Представляет финансовую операцию (доход или расход).
 * Операция привязана к конкретному счету и может быть привязана к категории.
 * Операции неизменяемы после создания (immutable).
 */
@Getter
@ToString
@EqualsAndHashCode(of = "id")
@AllArgsConstructor
public class Operation {

    /** Уникальный идентификатор операции */
    private final UUID id;

    /** Тип операции: доход (INCOME) или расход (EXPENSE) */
    private final OperationType type;

    /** ID счета, к которому относится операция */
    private final UUID accountId;

    /** ID категории операции (может быть null) */
    private final UUID categoryId;

    /** Сумма операции (всегда положительная) */
    private final BigDecimal amount;

    /** Дата совершения операции */
    private final LocalDate date;

    /** Описание операции (необязательное поле) */
    private final String description;

    /**
     * Создает новую операцию с автоматической генерацией ID.
     * Удобный конструктор для повседневного использования.
     *
     * @param type тип операции
     * @param accountId ID счета
     * @param categoryId ID категории (может быть null)
     * @param amount сумма (должна быть положительной)
     * @param date дата операции
     * @param description описание
     */
    public Operation(OperationType type,
                     UUID accountId,
                     UUID categoryId,
                     BigDecimal amount,
                     LocalDate date,
                     String description) {
        this(UUID.randomUUID(), type, accountId, categoryId, amount, date, description);
    }
}