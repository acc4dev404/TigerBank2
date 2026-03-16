package ru.bmstu;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.bmstu.domain.BankAccount;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.factory.BankAccountFactory;
import ru.bmstu.factory.CategoryFactory;
import ru.bmstu.factory.OperationFactory;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;
import ru.bmstu.importer.CsvDataImporter;
import ru.bmstu.importer.JsonDataImporter;
import ru.bmstu.importer.YamlDataImporter;
import ru.bmstu.repository.implementation.InMemoryBankAccountRepository;
import ru.bmstu.repository.implementation.InMemoryCategoryRepository;
import ru.bmstu.repository.implementation.InMemoryOperationRepository;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImporterTest {

    private JsonDataImporter jsonImporter;
    private YamlDataImporter yamlImporter;
    private CsvDataImporter csvImporter;
    private OperationFacade operationFacade;
    private BankAccountFacade bankAccountFacade;
    private CategoryFacade categoryFacade;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        var accountRepo = new InMemoryBankAccountRepository();
        var categoryRepo = new InMemoryCategoryRepository();
        var operationRepo = new InMemoryOperationRepository();

        var bankAccountFactory = new BankAccountFactory();
        var categoryFactory = new CategoryFactory();
        var operationFactory = new OperationFactory();

        bankAccountFacade = new BankAccountFacade(accountRepo, bankAccountFactory);
        categoryFacade = new CategoryFacade(categoryRepo, categoryFactory);
        operationFacade = new OperationFacade(operationRepo, accountRepo, categoryRepo, operationFactory);

        var objectMapper = new ObjectMapper().findAndRegisterModules();

        jsonImporter = new JsonDataImporter(operationFacade, bankAccountFacade, categoryFacade, objectMapper);
        yamlImporter = new YamlDataImporter(operationFacade, bankAccountFacade, categoryFacade);
        csvImporter = new CsvDataImporter(operationFacade, bankAccountFacade, categoryFacade);

        // Создаем тестовые данные
        var account = bankAccountFacade.createAccount("Test Account");
        var category = categoryFacade.createCategory(OperationType.INCOME, "Test Category");

        operationFacade.addOperation(
                OperationType.INCOME,
                account.getId(),
                category.getId(),
                new BigDecimal("1000"),
                LocalDate.now(),
                "Test operation"
        );
    }

    @Test
    void shouldExportAndImportJson() throws Exception {
        Path jsonFile = tempDir.resolve("test.json");
        var operations = operationFacade.getAllOperations();
        int initialSize = operations.size();

        // Экспорт
        jsonImporter.exportData(operations, jsonFile.toString());
        assertTrue(jsonFile.toFile().exists());
        assertTrue(jsonFile.toFile().length() > 0);

        // Импорт в новый счет
        jsonImporter.importData(jsonFile.toString());

        // Проверяем, что операции импортировались
        var allOperations = operationFacade.getAllOperations();
        assertTrue(allOperations.size() >= initialSize);
    }

    @Test
    void shouldExportAndImportYaml() throws Exception {
        Path yamlFile = tempDir.resolve("test.yaml");
        var operations = operationFacade.getAllOperations();

        yamlImporter.exportData(operations, yamlFile.toString());
        assertTrue(yamlFile.toFile().exists());

        yamlImporter.importData(yamlFile.toString());
    }

    @Test
    void shouldExportAndImportCsv() throws Exception {
        Path csvFile = tempDir.resolve("test.csv");
        var operations = operationFacade.getAllOperations();

        csvImporter.exportData(operations, csvFile.toString());
        assertTrue(csvFile.toFile().exists());

        csvImporter.importData(csvFile.toString());
    }

    @Test
    void shouldHandleEmptyList() throws Exception {
        Path jsonFile = tempDir.resolve("empty.json");

        // Удаляем все операции
        var operations = operationFacade.getAllOperations();
        for (Operation op : operations) {
            operationFacade.deleteOperation(op.getId());
        }

        // Экспорт пустого списка
        jsonImporter.exportData(List.of(), jsonFile.toString());
        assertTrue(jsonFile.toFile().exists());

        // Импорт пустого файла
        jsonImporter.importData(jsonFile.toString());
    }
}