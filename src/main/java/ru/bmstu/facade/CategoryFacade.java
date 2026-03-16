package ru.bmstu.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.bmstu.annotation.Measured;
import ru.bmstu.domain.Category;
import ru.bmstu.domain.OperationType;
import ru.bmstu.factory.CategoryFactory; // ← используется конкретная фабрика
import ru.bmstu.repository.CategoryRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Фасад для работы с категориями.
 * Предоставляет унифицированный интерфейс для всех операций с категориями:
 * создание, получение по ID, получение по типу, удаление.
 * Скрывает сложность взаимодействия с репозиторием и фабрикой.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryFacade {

    private final CategoryRepository categoryRepository;
    private final CategoryFactory categoryFactory; // Внедрение конкретной фабрики

    /**
     * Создает новую категорию.
     * Использует фабрику для создания объекта и репозиторий для сохранения.
     *
     * @param type тип категории (INCOME или EXPENSE)
     * @param name название категории
     * @return созданная категория
     */
    @Measured
    public Category createCategory(OperationType type, String name) {
        log.info("Creating category: {} of type: {}", name, type);
        Category category = categoryFactory.createCategory(type, name); // использование фабрики
        return categoryRepository.save(category);
    }

    /**
     * Получает категорию по ID.
     *
     * @param id идентификатор категории
     * @return найденная категория
     * @throws IllegalArgumentException если категория не найдена
     */
    @Measured
    public Category getCategory(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + id));
    }

    /**
     * Получает список всех категорий.
     *
     * @return список всех категорий
     */
    @Measured
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Получает категории отфильтрованные по типу.
     *
     * @param type тип категории
     * @return список категорий указанного типа
     */
    @Measured
    public List<Category> getCategoriesByType(OperationType type) {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getType() == type)
                .collect(Collectors.toList());
    }

    /**
     * Удаляет категорию по ID.
     * TODO: Добавить проверку на наличие операций с этой категорией
     *
     * @param id идентификатор категории
     * @throws IllegalArgumentException если категория не найдена
     */
    @Measured
    public void deleteCategory(UUID id) {
        if (!categoryRepository.exists(id)) {
            throw new IllegalArgumentException("Категория не найдена: " + id);
        }
        categoryRepository.delete(id);
        log.info("Category deleted: {}", id);
    }

    /**
     * Получает название категории по ID.
     *
     * @param id идентификатор категории
     * @return название категории
     */
    @Measured
    public String getCategoryName(UUID id) {
        return getCategory(id).getName();
    }
}