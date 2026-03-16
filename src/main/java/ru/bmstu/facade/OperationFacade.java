package ru.bmstu.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.bmstu.annotation.Measured;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.factory.OperationFactory; // ← используется конкретная фабрика
import ru.bmstu.repository.BankAccountRepository;
import ru.bmstu.repository.CategoryRepository;
import ru.bmstu.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Фасад для работы с операциями.
 * Предоставляет унифицированный интерфейс для всех операций с операциями:
 * добавление, получение по счету, получение по датам, удаление.
 * Автоматически обновляет баланс счета при добавлении операции.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperationFacade {

    private final OperationRepository operationRepository;
    private final BankAccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final OperationFactory operationFactory; // Внедрение конкретной фабрики

    /**
     * Добавляет новую операцию.
     * Выполняет следующие шаги:
     * 1. Проверяет существование счета
     * 2. Проверяет существование категории (если указана)
     * 3. Создает операцию через фабрику
     * 4. Обновляет баланс счета
     * 5. Сохраняет операцию
     *
     * @param type тип операции
     * @param accountId ID счета
     * @param categoryId ID категории (может быть null)
     * @param amount сумма
     * @param date дата
     * @param description описание
     * @return созданная операция
     * @throws IllegalArgumentException если счет или категория не найдены
     */
    @Measured
    public Operation addOperation(OperationType type, UUID accountId, UUID categoryId,
                                  BigDecimal amount, LocalDate date, String description) {
        log.info("Adding operation: {} of amount: {} to account: {}", type, amount, accountId);

        // Проверяем существование счета
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счет не найден: " + accountId));

        // Проверяем существование категории (если указана)
        if (categoryId != null) {
            categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + categoryId));
        }

        // Создаем операцию через фабрику
        Operation operation = operationFactory.createOperation(type, accountId, categoryId, amount, date, description);

        // Обновляем баланс счета
        account.apply(operation);
        accountRepository.save(account);

        // Сохраняем операцию
        return operationRepository.save(operation);
    }

    /**
     * Получает все операции.
     *
     * @return список всех операций
     */
    @Measured
    public List<Operation> getAllOperations() {
        return operationRepository.findAll();
    }

    /**
     * Получает операции по счету.
     *
     * @param accountId ID счета
     * @return список операций для указанного счета
     */
    @Measured
    public List<Operation> getOperationsByAccount(UUID accountId) {
        return operationRepository.findByAccountId(accountId);
    }

    /**
     * Получает операции за указанный период.
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return список операций за период
     */
    @Measured
    public List<Operation> getOperationsByDateRange(LocalDate start, LocalDate end) {
        return operationRepository.findByDateRange(start, end);
    }

    /**
     * Удаляет операцию по ID.
     * TODO: Добавить пересчет баланса счета после удаления
     *
     * @param id идентификатор операции
     */
    @Measured
    public void deleteOperation(UUID id) {
        operationRepository.delete(id);
        log.info("Operation deleted: {}", id);
    }
}