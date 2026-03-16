package ru.bmstu.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.bmstu.annotation.Measured;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.repository.CategoryRepository;
import ru.bmstu.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервис для аналитических расчетов.
 * Содержит методы для группировки доходов/расходов по категориям,
 * расчета ежедневного баланса и формирования сводок.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final OperationRepository operationRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Получает доходы, сгруппированные по категориям за указанный период.
     *
     * Алгоритм:
     * 1. Фильтруем операции по периоду
     * 2. Оставляем только доходы (INCOME) с непустой категорией
     * 3. Группируем по названию категории
     * 4. Суммируем суммы в каждой группе
     *
     * @param start начальная дата периода (включительно)
     * @param end конечная дата периода (включительно)
     * @return Map, где ключ - название категории, значение - общая сумма доходов
     */
    @Measured
    public Map<String, BigDecimal> getIncomeByCategory(LocalDate start, LocalDate end) {
        return getOperationsByPeriod(start, end).stream()
                .filter(op -> op.getType() == OperationType.INCOME)
                .filter(op -> op.getCategoryId() != null)
                .collect(Collectors.groupingBy(
                        op -> categoryRepository.findById(op.getCategoryId())
                                .map(c -> c.getName())
                                .orElse("Без категории"),
                        Collectors.mapping(Operation::getAmount,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    /**
     * Получает расходы, сгруппированные по категориям за указанный период.
     *
     * @param start начальная дата периода
     * @param end конечная дата периода
     * @return Map с расходами по категориям
     */
    @Measured
    public Map<String, BigDecimal> getExpenseByCategory(LocalDate start, LocalDate end) {
        return getOperationsByPeriod(start, end).stream()
                .filter(op -> op.getType() == OperationType.EXPENSE)
                .filter(op -> op.getCategoryId() != null)
                .collect(Collectors.groupingBy(
                        op -> categoryRepository.findById(op.getCategoryId())
                                .map(c -> c.getName())
                                .orElse("Без категории"),
                        Collectors.mapping(Operation::getAmount,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    /**
     * Получает ежедневный баланс за указанный период.
     * Для каждой даты суммируются доходы (положительно) и расходы (отрицательно).
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return Map, где ключ - дата, значение - баланс на эту дату
     */
    @Measured
    public Map<LocalDate, BigDecimal> getDailyBalance(LocalDate start, LocalDate end) {
        return getOperationsByPeriod(start, end).stream()
                .collect(Collectors.groupingBy(
                        Operation::getDate,
                        Collectors.mapping(op -> op.getType() == OperationType.INCOME
                                        ? op.getAmount()
                                        : op.getAmount().negate(),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    /**
     * Получает сводку по всем категориям за все время.
     * Доходы отображаются положительными, расходы - отрицательными.
     *
     * @return Map с итогами по категориям
     */
    @Measured
    public Map<String, BigDecimal> getCategorySummary() {
        return operationRepository.findAll().stream()
                .filter(op -> op.getCategoryId() != null)
                .collect(Collectors.groupingBy(
                        op -> categoryRepository.findById(op.getCategoryId())
                                .map(c -> c.getName() + " (" + c.getType() + ")")
                                .orElse("Без категории"),
                        Collectors.mapping(op -> op.getType() == OperationType.INCOME
                                        ? op.getAmount()
                                        : op.getAmount().negate(),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
    }

    @Measured
    public BigDecimal getNetIncome(LocalDate start, LocalDate end) {
        return getOperationsByPeriod(start, end).stream()
                .map(op -> op.getType() == OperationType.INCOME ? op.getAmount() : op.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Вспомогательный метод для получения операций за период.
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return список операций за период
     */
    private List<Operation> getOperationsByPeriod(LocalDate start, LocalDate end) {
        return operationRepository.findAll().stream()
                .filter(op -> !op.getDate().isBefore(start) && !op.getDate().isAfter(end))
                .collect(Collectors.toList());
    }
}