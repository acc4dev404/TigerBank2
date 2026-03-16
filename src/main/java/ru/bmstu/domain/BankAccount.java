package ru.bmstu.domain;

import lombok.Getter;
import lombok.ToString;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Представляет банковский счет пользователя.
 * Содержит информацию о названии счета и текущем балансе.
 * Баланс изменяется при добавлении операций дохода или расхода.
 */
@Getter
@ToString
@EqualsAndHashCode(of = "id")
public class BankAccount {

    /** Уникальный идентификатор счета */
    private final UUID id;

    /** Название счета (например "Основной счет", "Накопительный") */
    private final String name;

    /** Текущий баланс счета в рублях */
    private BigDecimal balance;

    /**
     * Создает новый банковский счет с указанным названием.
     * Генерирует уникальный идентификатор и устанавливает начальный баланс 0.
     *
     * @param name название счета (не может быть null или пустым)
     * @throws IllegalArgumentException если name null или пуст
     */
    public BankAccount(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название счета не может быть пустым");
        }
        this.id = UUID.randomUUID();
        this.name = name;
        this.balance = BigDecimal.ZERO;
    }

    /**
     * Применяет операцию к счету, обновляя баланс.
     * Для дохода - увеличивает баланс, для расхода - уменьшает.
     * Этот метод вызывается при добавлении новой операции.
     *
     * @param operation операция для применения (не может быть null)
     * @throws IllegalArgumentException если operation null
     */
    public void apply(Operation operation) {
        if (operation == null) {
            throw new IllegalArgumentException("Операция не может быть null");
        }
        if (operation.getType() == OperationType.INCOME) {
            balance = balance.add(operation.getAmount());
        } else {
            balance = balance.subtract(operation.getAmount());
        }
    }

    /**
     * Пересчитывает баланс счета на основе списка операций.
     * Используется для синхронизации при обнаружении несоответствий.
     * Алгоритм: сумма всех доходов минус сумма всех расходов.
     *
     * @param operations список операций для пересчета
     */
    public void recalculate(List<Operation> operations) {
        this.balance = operations.stream()
                .map(op -> op.getType() == OperationType.INCOME
                        ? op.getAmount()
                        : op.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}