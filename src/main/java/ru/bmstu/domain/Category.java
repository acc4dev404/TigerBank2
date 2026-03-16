package ru.bmstu.domain;

import lombok.Getter;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Представляет категорию для классификации операций.
 * Категории делятся на доходы (INCOME) и расходы (EXPENSE).
 * Примеры категорий: "Зарплата", "Продукты", "Транспорт", "Развлечения".
 */
@Getter
@ToString
@EqualsAndHashCode(of = "id")
public class Category {

    /** Уникальный идентификатор категории */
    private final UUID id;

    /** Тип категории: INCOME (доход) или EXPENSE (расход) */
    @NotNull(message = "Тип категории обязателен")
    private final OperationType type;

    /** Название категории (например "Зарплата", "Продукты") */
    @NotBlank(message = "Название категории обязательно")
    private final String name;

    /**
     * Создает новую категорию с указанным типом и названием.
     * Генерирует уникальный идентификатор.
     *
     * @param type тип категории (INCOME или EXPENSE)
     * @param name название категории (например "Зарплата", "Продукты")
     * @throws IllegalArgumentException если type null или name пустое
     */
    public Category(OperationType type, String name) {
        if (type == null) {
            throw new IllegalArgumentException("Тип категории не может быть null");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
        this.id = UUID.randomUUID();
        this.type = type;
        this.name = name;
    }
}