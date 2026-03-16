package ru.bmstu.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.bmstu.annotation.Measured;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.factory.BankAccountFactory; // ← используется конкретная фабрика
import ru.bmstu.repository.BankAccountRepository;

import java.util.List;
import java.util.UUID;

/**
 * Фасад для работы с банковскими счетами.
 * Предоставляет унифицированный интерфейс для всех операций со счетами:
 * создание, получение, удаление, получение сводки.
 * Скрывает сложность взаимодействия с репозиторием и фабрикой.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BankAccountFacade {

    private final BankAccountRepository accountRepository;
    private final BankAccountFactory bankAccountFactory; // Внедрение конкретной фабрики

    /**
     * Создает новый банковский счет.
     * Использует фабрику для создания объекта и репозиторий для сохранения.
     *
     * @param name название счета
     * @return созданный счет
     */
    @Measured
    public BankAccount createAccount(String name) {
        log.info("Creating account with name: {}", name);
        BankAccount account = bankAccountFactory.createBankAccount(name); // ← использование
        return accountRepository.save(account);
    }

    /**
     * Получает счет по его ID.
     *
     * @param id идентификатор счета
     * @return найденный счет
     * @throws IllegalArgumentException если счет не найден
     */
    @Measured
    public BankAccount getAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Счет не найден: " + id));
    }

    /**
     * Получает список всех счетов.
     *
     * @return список всех счетов
     */
    @Measured
    public List<BankAccount> getAllAccounts() {
        return accountRepository.findAll();
    }

    /**
     * Удаляет счет по ID.
     * TODO: Добавить проверку на наличие операций перед удалением
     *
     * @param id идентификатор счета
     * @throws IllegalArgumentException если счет не найден
     */
    @Measured
    public void deleteAccount(UUID id) {
        if (!accountRepository.exists(id)) {
            throw new IllegalArgumentException("Счет не найден: " + id);
        }
        accountRepository.delete(id);
        log.info("Account deleted: {}", id);
    }

    /**
     * Получает краткую сводку по счету: название и баланс.
     *
     * @param accountId идентификатор счета
     * @return строка с информацией о счете
     */
    @Measured
    public String getAccountSummary(UUID accountId) {
        BankAccount account = getAccount(accountId);
        return String.format("""
            Счет: %s
            Баланс: %s
            """, account.getName(), formatAmount(account.getBalance()));
    }

    /**
     * Форматирует денежную сумму для отображения.
     *
     * @param amount сумма
     * @return отформатированная строка с символом рубля
     */
    private String formatAmount(java.math.BigDecimal amount) {
        return String.format("%,.2f ₽", amount);
    }
}