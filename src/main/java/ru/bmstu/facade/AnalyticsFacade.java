package ru.bmstu.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.bmstu.annotation.Measured;
import ru.bmstu.service.AnalyticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Фасад для аналитики.
 * Предоставляет унифицированный интерфейс для всех аналитических методов:
 * доходы по категориям, расходы по категориям, ежедневный баланс.
 * Также содержит метод для форматированного вывода аналитики.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsFacade {

    private final AnalyticsService analyticsService;

    /**
     * Получает доходы, сгруппированные по категориям за период.
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return Map {категория -> сумма доходов}
     */
    @Measured
    public Map<String, BigDecimal> getIncomeByCategory(LocalDate start, LocalDate end) {
        return analyticsService.getIncomeByCategory(start, end);
    }

    /**
     * Получает расходы, сгруппированные по категориям за период.
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return Map {категория -> сумма расходов}
     */
    @Measured
    public Map<String, BigDecimal> getExpenseByCategory(LocalDate start, LocalDate end) {
        return analyticsService.getExpenseByCategory(start, end);
    }

    /**
     * Получает ежедневный баланс за период.
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return Map {дата -> баланс на эту дату}
     */
    @Measured
    public Map<LocalDate, BigDecimal> getDailyBalance(LocalDate start, LocalDate end) {
        return analyticsService.getDailyBalance(start, end);
    }

    /**
     * Получает сводку по всем категориям за все время.
     *
     * @return Map {категория (с типом) -> итог}
     */
    @Measured
    public Map<String, BigDecimal> getCategorySummary() {
        return analyticsService.getCategorySummary();
    }

    /**
     * Получает чистый доход (доходы минус расходы) за период.
     *
     * @param start начальная дата
     * @param end конечная дата
     * @return чистый доход
     */
    @Measured
    public BigDecimal getNetIncome(LocalDate start, LocalDate end) {
        return analyticsService.getNetIncome(start, end);
    }

    /**
     * Выводит отформатированную аналитику за период в консоль.
     * Используется в пользовательском интерфейсе.
     *
     * @param start начальная дата
     * @param end конечная дата
     */
    @Measured
    public void printAnalytics(LocalDate start, LocalDate end) {
        System.out.println("\n════ АНАЛИТИКА ════");
        System.out.println("Период: " + start + " - " + end);

        BigDecimal netIncome = getNetIncome(start, end);
        System.out.println("Чистый доход: " + formatAmount(netIncome));

        System.out.println("\nДоходы по категориям:");
        getIncomeByCategory(start, end).forEach((cat, amount) ->
                System.out.println("  • " + cat + ": " + formatAmount(amount)));

        System.out.println("\nРасходы по категориям:");
        getExpenseByCategory(start, end).forEach((cat, amount) ->
                System.out.println("  • " + cat + ": " + formatAmount(amount)));
    }

    /**
     * Форматирует денежную сумму для отображения.
     *
     * @param amount сумма
     * @return отформатированная строка
     */
    private String formatAmount(BigDecimal amount) {
        return String.format("%,.2f ₽", amount);
    }
}