package ru.bmstu.importer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.bmstu.annotation.Measured;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Абстрактный класс для импорта/экспорта данных.
 * Реализует паттерн "Шаблонный метод".
 *
 * Определяет общий алгоритм импорта данных:
 * 1. Парсинг файла (специфично для каждого формата)
 * 2. Валидация данных (общая)
 * 3. Создание недостающих счетов (общая)
 * 4. Создание недостающих категорий (общая)
 * 5. Импорт операций (общая)
 */
@Slf4j
@RequiredArgsConstructor
public abstract class DataImporter {

    protected final OperationFacade operationFacade;
    protected final BankAccountFacade bankAccountFacade;
    protected final CategoryFacade categoryFacade;

    /**
     * Шаблонный метод для импорта данных.
     * Определяет последовательность шагов импорта.
     *
     * @param filePath путь к файлу для импорта
     * @throws Exception если произошла ошибка при импорте
     */
    @Measured
    public final void importData(String filePath) throws Exception {
        log.info("Starting import from file: {}", filePath);

        // 1. Парсинг файла (реализуется в подклассах)
        List<RawOperationData> rawData = parseFile(filePath);

        // 2. Валидация данных (общая для всех форматов)
        validateData(rawData);

        // 3. Создание недостающих счетов
        prepareAccounts(rawData);

        // 4. Создание недостающих категорий
        prepareCategories(rawData);

        // 5: Импорт операций
        importOperations(rawData);

        log.info("Import completed successfully");
    }

    /**
     * Шаблонный метод для экспорта данных.
     *
     * @param operations список операций для экспорта
     * @param filePath путь к файлу для экспорта
     * @throws Exception если произошла ошибка при экспорте
     */
    @Measured
    public final void exportData(List<Operation> operations, String filePath) throws Exception {
        log.info("Starting export to file: {}", filePath);
        writeToFile(operations, filePath);
        log.info("Export completed successfully");
    }

    /**
     * Абстрактный метод для парсинга файла.
     * Реализуется в классах-наследниках для каждого формата.
     *
     * @param filePath путь к файлу
     * @return список сырых данных операций
     * @throws Exception если произошла ошибка при парсинге
     */
    protected abstract List<RawOperationData> parseFile(String filePath) throws Exception;

    /**
     * Абстрактный метод для записи в файл.
     * Реализуется в классах-наследниках для каждого формата.
     *
     * @param operations список операций
     * @param filePath путь к файлу
     * @throws Exception если произошла ошибка при записи
     */
    protected abstract void writeToFile(List<Operation> operations, String filePath) throws Exception;

    /**
     * Валидация данных.
     * Проверяет корректность суммы и типа операции.
     * Может быть переопределена в подклассах для дополнительной валидации.
     *
     * @param data список сырых данных для валидации
     * @throws IllegalArgumentException если данные некорректны
     */
    protected void validateData(List<RawOperationData> data) {
        for (RawOperationData op : data) {
            if (op.amount == null || op.amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Некорректная сумма операции");
            }
            if (op.type == null) {
                throw new IllegalArgumentException("Не указан тип операции");
            }
        }
    }

    /**
     * Подготовка счетов.
     * Создает недостающие счета на основе ID из импортируемых данных.
     *
     * @param data список сырых данных
     */
    private void prepareAccounts(List<RawOperationData> data) {
        data.stream()
                .map(op -> op.accountId)
                .distinct()
                .forEach(accountId -> {
                    try {
                        bankAccountFacade.getAccount(accountId);
                    } catch (IllegalArgumentException e) {
                        String accountName = "Импортированный счет " + accountId.toString().substring(0, 8);
                        bankAccountFacade.createAccount(accountName);
                        log.info("Created new account: {}", accountName);
                    }
                });
    }

    /**
     * Подготовка категорий.
     * Создает недостающие категории на основе ID из импортируемых данных.
     * TODO: Определять тип категории (INCOME/EXPENSE) из контекста
     *
     * @param data список сырых данных
     */
    private void prepareCategories(List<RawOperationData> data) {
        data.stream()
                .filter(op -> op.categoryId != null)
                .map(op -> op.categoryId)
                .distinct()
                .forEach(categoryId -> {
                    try {
                        categoryFacade.getCategory(categoryId);
                    } catch (IllegalArgumentException e) {
                        String categoryName = "Импортированная категория " + categoryId.toString().substring(0, 8);
                        categoryFacade.createCategory(OperationType.EXPENSE, categoryName);
                        log.info("Created new category: {}", categoryName);
                    }
                });
    }

    /**
     * Импорт операций.
     * Добавляет все операции из сырых данных через фасад.
     *
     * @param data список сырых данных
     */
    private void importOperations(List<RawOperationData> data) {
        for (RawOperationData op : data) {
            operationFacade.addOperation(
                    op.type,
                    op.accountId,
                    op.categoryId,
                    op.amount,
                    op.date,
                    op.description
            );
        }
        log.info("Imported {} operations", data.size());
    }

    /**
     * Внутренний класс для сырых данных операции.
     * Используется при парсинге файлов до создания полноценных объектов Operation.
     */
    protected static class RawOperationData {
        public final OperationType type;
        public final UUID accountId;
        public final UUID categoryId;
        public final BigDecimal amount;
        public final LocalDate date;
        public final String description;

        public RawOperationData(OperationType type, UUID accountId,
                                UUID categoryId, BigDecimal amount,
                                LocalDate date, String description) {
            this.type = type;
            this.accountId = accountId;
            this.categoryId = categoryId;
            this.amount = amount;
            this.date = date;
            this.description = description;
        }
    }
}