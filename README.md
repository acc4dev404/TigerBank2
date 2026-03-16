# TigerBank - Модуль учета финансов

## Предметная область

Программа моделирует систему учета личных финансов для банковского приложения "ТигрБанк" (Московский зоопарк). 
Система позволяет пользователям:

- **Управлять банковскими счетами** (создание, просмотр, переключение между счетами)
- **Создавать категории** доходов и расходов (например: "Зарплата", "Продукты", "Кафе")
- **Вести учет операций** (доходы и расходы с привязкой к счетам и категориям)
- **Анализировать финансы** (баланс за период, группировка по категориям)
- **Импортировать/экспортировать данные** в форматах JSON, YAML, CSV
- **Пересчитывать баланс** при выявлении несоответствий
- **Измерять время выполнения** пользовательских сценариев

### Основные доменные классы:
- **BankAccount** - банковский счет (id, название, баланс)
- **Category** - категория операции (id, тип: INCOME/EXPENSE, название)
- **Operation** - финансовая операция (id, тип, ссылки на счет и категорию, сумма, дата, описание)
- **OperationType** - enum (INCOME, EXPENSE)

---

## Технологический стек

- **Java 21** - современная версия языка
- **Spring Boot 3** - DI контейнер и основа приложения
- **Lombok** - сокращение boilerplate кода (@Slf4j, @RequiredArgsConstructor)
- **MapStruct** - маппинг между Entity и DTO
- **Jackson** - работа с JSON и YAML
- **OpenCSV** - работа с CSV файлами
- **JUnit 5** - модульное тестирование
- **Maven** - сборка проекта
- **AspectJ** - для измерения производительности (AOP)

---

## Скринкаст
Видео находится в папке `assets/Скринкаст.mkv`

---

## Запуск приложения

### Предварительные требования
- JDK 21 или выше
- Maven 3.8+

### Сборка проекта

```bash
mvn clean compile
```

### Запуск приложения

```bash
mvn spring-boot:run
```

Или через Java:

```bash
mvn package
java -jar target/tigerbank-1.0-SNAPSHOT.jar
```

После запуска откроется интерактивное меню:

```
════ ГЛАВНОЕ МЕНЮ ════
Текущий счет: Основной счет | Баланс: 0,00 ₽
═══════════════════════════════════════════
1. Добавить доход
2. Добавить расход
3. Показать баланс
4. Аналитика
5. Управление категориями
6. Управление счетами
7. Пересчитать баланс
8. Экспорт данных
9. Импорт данных
10. Все операции
0. Выход
Выберите действие:
```

---

## Запуск тестов

### Запуск всех тестов

```bash
mvn test
```

### Запуск конкретного тестового класса

```bash
mvn -Dtest=FinancialServiceTest test
mvn -Dtest=AnalyticsServiceTest test
mvn -Dtest=CommandTest test
mvn -Dtest=ImporterTest test
mvn -Dtest=FactoryTest test
mvn -Dtest=FacadeTest test
```

### Отчет о покрытии тестами

```bash
mvn test
```
Всего реализовано **6 тестовых классов**, покрывающих как бизнес-логику, так и реализацию паттернов.

---

## Архитектура и паттерны GoF

### 1. Фабричный метод (Factory Method)
**Где реализован**: пакет `factory`

**Назначение**: инкапсулирует логику создания объектов доменной модели с валидацией входных данных.

**Классы**:
- `DomainFactory` - интерфейс фабрики
- `BankAccountFactory` - создает объекты BankAccount
- `CategoryFactory` - создает объекты Category
- `OperationFactory` - создает объекты Operation

**Преимущества**:
- Единое место создания объектов с валидацией
- Легко добавлять новые типы объектов
- Изоляция логики создания от бизнес-логики

**Пример использования**:

```java
@Component
public class BankAccountFactory implements DomainFactory {
    @Override
    public BankAccount createBankAccount(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название счета не может быть пустым");
        }
        return new BankAccount(name.trim());
    }
}
```

### 2. Фасад (Facade)
**Где реализован**: пакет `facade`

**Назначение**: объединяет связанные операции в одном классе, предоставляя простой интерфейс для работы со сложными подсистемами.

**Классы**:
- `BankAccountFacade` - все операции со счетами (создание, получение, удаление)
- `CategoryFacade` - все операции с категориями (создание, получение по типу, удаление)
- `OperationFacade` - все операции с операциями (добавление, получение по счету, удаление)
- `AnalyticsFacade` - все аналитические методы (доходы/расходы по категориям, баланс за период)

**Преимущества**:
- Упрощает использование (один класс вместо многих)
- Снижает связанность между компонентами
- Инкапсулирует сложность взаимодействия

**Пример использования**:

```java

@Component
@RequiredArgsConstructor
public class BankAccountFacade {
    private final BankAccountRepository accountRepository;
    private final BankAccountFactory bankAccountFactory;

    public BankAccount createAccount(String name) {
        BankAccount account = bankAccountFactory.createBankAccount(name);
        return accountRepository.save(account);
    }
}
```

### 3. Команда (Command)
**Где реализован**: пакет `command`

**Назначение**: каждый пользовательский сценарий представлен отдельным классом, что позволяет инкапсулировать запрос как объект.

**Классы**:
- `Command` - интерфейс команды
- `AddIncomeCommand`, `AddExpenseCommand` - команды добавления операций
- `ShowBalanceCommand`, `ShowAnalyticsCommand` - команды просмотра
- `ManageCategoriesCommand`, `ManageAccountsCommand` - команды управления
- `ExportCommand`, `ImportCommand` - команды работы с файлами
- `RecalculateBalanceCommand`, `ShowAllOperationsCommand` - служебные команды
- `ExitCommand` - команда выхода
- `CommandInvoker` - инвокер для выполнения команд

**Преимущества**:
- Легко добавлять новые сценарии без изменения существующего кода
- Каждая команда тестируется отдельно
- Можно логировать, отменять, ставить в очередь
- Инкапсуляция пользовательского ввода

**Пример использования**:

```java
public class AddIncomeCommand implements Command {
    private final OperationFacade operationFacade;
    private final CategoryFacade categoryFacade;
    private final Scanner scanner;
    private final UUID accountId;

    @Override
    public void execute() {
        // логика добавления дохода
    }
}
```

### 4. Шаблонный метод (Template Method)
**Где реализован**: пакет `importer`

**Назначение**: определяет скелет алгоритма импорта/экспорта, делегируя специфичные шаги подклассам.

**Классы**:
- `DataImporter` - абстрактный класс с шаблонными методами `importData()` и `exportData()`
- `JsonDataImporter` - реализация для JSON формата
- `YamlDataImporter` - реализация для YAML формата
- `CsvDataImporter` - реализация для CSV формата

**Структура шаблонного метода**:

```java
public abstract class DataImporter {
    public final void importData(String filePath) throws Exception {
        List<RawOperationData> rawData = parseFile(filePath);  // абстрактный
        validateData(rawData);                                  // общий
        prepareAccounts(rawData);                               // общий
        prepareCategories(rawData);                             // общий
        importOperations(rawData);                              // общий
    }
    
    protected abstract List<RawOperationData> parseFile(String filePath) throws Exception;
}
```

**Преимущества**:
- Избегает дублирования кода (общая логика в одном месте)
- Легко добавить новый формат (нужно реализовать только 2 метода)
- Инкапсуляция алгоритма

---

## Принципы SOLID

### S - Single Responsibility Principle (Принцип единственной ответственности)
Каждый класс имеет одну четкую причину для изменения:

| Класс | Ответственность |
|-------|-----------------|
| `BankAccount` | Хранение состояния счета и расчет баланса |
| `Category` | Хранение информации о категории |
| `Operation` | Хранение данных операции |
| `BankAccountFacade` | Только работа со счетами |
| `CategoryFacade` | Только работа с категориями |
| `OperationFacade` | Только работа с операциями |
| `AnalyticsFacade` | Только аналитика |
| `JsonDataImporter` | Только парсинг JSON |

### O - Open/Closed Principle (Принцип открытости/закрытости)
Классы открыты для расширения, но закрыты для модификации:

- **Репозитории**: интерфейсы `BankAccountRepository`, `CategoryRepository`, `OperationRepository` позволяют добавлять новые реализации (InMemory, JPA, MongoDB) без изменения существующего кода
- **Импортеры**: можно добавить `XmlDataImporter`, не меняя `DataImporter`
- **Команды**: можно добавить новую команду, не меняя `CommandInvoker`

### L - Liskov Substitution Principle (Принцип подстановки Лисков)
Все реализации интерфейсов взаимозаменяемы:

- `InMemoryBankAccountRepository` можно заменить на `JpaBankAccountRepository` - код не сломается
- `JsonDataImporter` можно заменить на `YamlDataImporter` - алгоритм импорта тот же

### I - Interface Segregation Principle (Принцип разделения интерфейсов)
Интерфейсы содержат только необходимые методы:

- `BankAccountRepository` содержит только методы для работы со счетами
- `DomainFactory` содержит только методы создания объектов
- `Command` содержит только `execute()`, `getDescription()`, `isExit()`

### D - Dependency Inversion Principle (Принцип инверсии зависимостей)
Модули верхнего уровня не зависят от модулей нижнего уровня:

```java
@Service
public class FinancialService {
    // Зависимость от АБСТРАКЦИЙ (интерфейсов), а не от конкретных реализаций
    private final BankAccountFacade bankAccountFacade;
    private final CategoryFacade categoryFacade;
    private final OperationFacade operationFacade;
    private final AnalyticsFacade analyticsFacade;
}
```

---

## Принципы GRASP

### High Cohesion (Высокая связность)
- **BankAccountFacade** - все методы связаны с управлением счетами
- **CategoryFacade** - все методы связаны с управлением категориями
- **OperationFacade** - все методы связаны с управлением операциями
- **JsonDataImporter** - отвечает только за JSON формат

### Low Coupling (Низкая связанность)
- Фасады скрывают сложность репозиториев и фабрик
- Команды не знают о внутренней структуре друг друга
- Импортеры не зависят от конкретных форматов через шаблонный метод

---

## DI контейнер

В проекте используется Spring Boot DI контейнер:

### Способы внедрения зависимостей:

1. **Внедрение через конструктор (рекомендуемый)**:
```java
@Service
@RequiredArgsConstructor  // Lombok генерирует конструктор
public class FinancialService {
    private final BankAccountFacade bankAccountFacade;
    private final CategoryFacade categoryFacade;
    // Spring автоматически внедрит зависимости
}
```

2. **Аннотации для определения бинов**:
```java
@Repository     // для репозиториев
@Service        // для сервисов
@Component      // для общих компонентов (фасады, команды)
@Configuration  // для конфигурации
```

3. **Конфигурация бинов**:
```java
@Configuration
public class AppConfig {
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule());
    }
}
```

---

## CRUD операции

### Счета (BankAccount)
- **Create**: `bankAccountFacade.createAccount(String name)`
- **Read**: `bankAccountFacade.getAccount(UUID id)`, `bankAccountFacade.getAllAccounts()`
- **Update**: обновление через операции (баланс меняется при добавлении операций)
- **Delete**: `bankAccountFacade.deleteAccount(UUID id)`

### Категории (Category)
- **Create**: `categoryFacade.createCategory(OperationType type, String name)`
- **Read**: `categoryFacade.getCategory(UUID id)`, `categoryFacade.getAllCategories()`, `categoryFacade.getCategoriesByType(OperationType type)`
- **Update**: не предусмотрено (можно реализовать при необходимости)
- **Delete**: `categoryFacade.deleteCategory(UUID id)`

### Операции (Operation)
- **Create**: `operationFacade.addOperation(...)`
- **Read**: `operationFacade.getAllOperations()`, `operationFacade.getOperationsByAccount(UUID accountId)`, `operationFacade.getOperationsByDateRange(LocalDate start, LocalDate end)`
- **Update**: не предусмотрено (операции неизменяемы)
- **Delete**: `operationFacade.deleteOperation(UUID id)`

---

## Функциональные требования

### Расчет финансов
- Создание, редактирование и удаление счетов
- Создание, редактирование и удаление категорий
- Создание, редактирование и удаление операций

### Аналитика
- Подсчет разницы доходов и расходов за выбранный период 
- Группировка доходов и расходов по категориям 
- Ежедневный баланс 

### Импорт и экспорт данных
- Экспорт в JSON, YAML, CSV
- Импорт из JSON, YAML, CSV
- Автоматическое создание недостающих счетов и категорий при импорте

### Управление данными
- Пересчет баланса в случае несоответствия
- Автоматический пересчет после импорта
- Ручной пересчет через меню

### Статистика
- Измерение времени работы пользовательских сценариев через AOP и аннотацию `@Measured`

---

## Проблемы при расширении

### Ситуация 1: Добавление нового формата файлов (XML)
**Без паттернов** пришлось бы модифицировать `FileService` (в этой реализации класс был упразднен в пользу паттерна Шаблонный метод):
```java
// Было
public void exportToJson() { ... }
public void exportToCsv() { ... }
// Добавляем XML - нужно менять класс
public void exportToXml() { ... } // ❌ Модификация
```

**С паттерном Шаблонный метод** можно создать новый класс:
```java
@Component
public class XmlDataImporter extends DataImporter {
    @Override
    protected List<RawOperationData> parseFile(String filePath) {
        // логика парсинга XML
    }
    @Override
    protected void writeToFile(List<Operation> operations, String filePath) {
        // логика записи XML
    }
} // ✅ Расширение без модификации
```

### Ситуация 2: Добавление нового пользовательского сценария
**Без паттернов** пришлось бы менять `ConsoleMenu` (в этой реализации класс был упразднен в пользу паттерна Команда) и добавлять логику:
```java
// Пришлось бы менять главный цикл и добавлять case
```

**С паттерном Команда** просто создаем новый класс:
```java
public class NewFeatureCommand implements Command {
    @Override
    public void execute() {
        // логика нового сценария
    }
}
// И регистрируем в CommandInvoker
commandInvoker.registerCommand(11, new NewFeatureCommand(...));
```

### Ситуация 3: Смена способа хранения данных
**Без абстракций** пришлось бы переписывать весь код.

**С паттерном Фасад и репозиториями** меняем только реализацию:
```java
// Было
@Repository
public class InMemoryBankAccountRepository implements BankAccountRepository { }

// Стало
@Repository
@Primary
public class JpaBankAccountRepository implements BankAccountRepository { }
// Клиентский код (фасады) не меняется! ✅
```

---

## Преимущества абстракций

### 1. **Тестируемость**
```java
@Test
void shouldExecuteAddIncomeCommand() {
    // Можно использовать mock-объекты
    var operationFacade = mock(OperationFacade.class);
    var command = new AddIncomeCommand(operationFacade, ...);
    // Легко тестировать изоляцию
}
```

### 2. **Гибкость**
```java
// Можно легко комбинировать разные реализации
var development = new BankAccountFacade(
    new InMemoryBankAccountRepository(),    // для разработки
    new BankAccountFactory()                 // фабрика
);

var production = new BankAccountFacade(
    new JpaBankAccountRepository(),          // для продакшена
    new BankAccountFactory()                  // та же фабрика
);
```

### 3. **Слабая связанность**
- Изменение в логике создания объектов меняем только в фабрике
- Изменение в формате файлов меняем только в конкретном импортере
- Изменение в пользовательском сценарии меняем только в конкретной команде

### 4. **Понятность кода**
Каждый пакет отвечает за свою область:
- `factory` - создание объектов
- `facade` - унифицированный интерфейс
- `command` - пользовательские сценарии
- `importer` - работа с файлами
- `repository` - хранение данных

### 5. **Масштабируемость**
- Легко добавлять новые форматы файлов
- Легко добавлять новые команды
- Легко менять способ хранения данных
- Легко добавлять новые виды аналитики

---

## Code Style

Проект следует стандартным соглашениям Java:

### Именование
- **Классы**: `BankAccount`, `FinancialService`, `JsonDataImporter` (PascalCase)
- **Методы**: `getAccount()`, `addOperation()`, `calculateNetIncome()` (camelCase)
- **Константы**: `MAX_BALANCE`, `DEFAULT_CATEGORY` (UPPER_SNAKE_CASE)
- **Пакеты**: `ru.bmstu.domain`, `ru.bmstu.service` (нижний регистр)

### Форматирование
- Отступы - 4 пробела
- Фигурные скобки на той же строке
- Пробелы вокруг операторов
- Длина строки до 120 символов

### Комментарии
- JavaDoc для публичных методов API
- Комментарии для сложной бизнес-логики
- TODO для незавершенного функционала

### Lombok
Используем для сокращения кода:
```java
@Slf4j          // логирование
@Getter         // геттеры
@ToString       // toString
@EqualsAndHashCode // equals и hashCode
@RequiredArgsConstructor // конструктор для final полей
```