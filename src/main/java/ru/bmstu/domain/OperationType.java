package ru.bmstu.domain;

import lombok.Getter;

/**
 * Перечисление типов финансовых операций.
 * Определяет, является операция доходом или расходом.
 */
@Getter
public enum OperationType {

    /** Доход - увеличивает баланс счета */
    INCOME("Доход"),

    /** Расход - уменьшает баланс счета */
    EXPENSE("Расход");

    /** Отображаемое название на русском языке */
    private final String displayName;

    /**
     * Конструктор для задания отображаемого имени.
     *
     * @param displayName название на русском
     */
    OperationType(String displayName) {
        this.displayName = displayName;
    }
}