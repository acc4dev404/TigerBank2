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
 * Реализация фабрики для создания объектов категорий.
 * Содержит валидацию входных данных перед созданием объекта.
 */
@Component
public class CategoryFactory implements DomainFactory {

    /**
     * Создает новый банковский счет.
     *
     * @param name название счета
     * @return никогда не возвращает (всегда исключение)
     * @throws UnsupportedOperationException всегда - нужно использовать BankAccountFactory
     */
    @Override
    public BankAccount createBankAccount(String name) {
        throw new UnsupportedOperationException("CategoryFactory не создает счета");
    }

    /**
     * Создает новую категорию.
     * TODO: Добавить проверку на уникальность имени в рамках типа
     *
     * @param type тип категории
     * @param name название категории
     * @return новый объект Category
     * @throws UnsupportedOperationException всегда - нужно использовать CategoryFactory
     */
    @Override
    public Category createCategory(OperationType type, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
        if (type == null) {
            throw new IllegalArgumentException("Тип категории должен быть указан");
        }
        return new Category(type, name.trim());
    }

    /**
     * Создает новую операцию.
     *
     * @param type тип операции
     * @param accountId ID счета
     * @param categoryId ID категории
     * @param amount сумма
     * @param date дата
     * @param description описание
     * @return никогда не возвращает (всегда исключение)
     * @throws UnsupportedOperationException всегда - нужно использовать OperationFactory
     */
    @Override
    public Operation createOperation(OperationType type, UUID accountId, UUID categoryId,
                                     BigDecimal amount, LocalDate date, String description) {
        throw new UnsupportedOperationException("CategoryFactory не создает операции");
    }
}