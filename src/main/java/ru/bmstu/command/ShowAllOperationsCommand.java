package ru.bmstu.command;

import lombok.RequiredArgsConstructor;
import ru.bmstu.domain.Operation;
import ru.bmstu.domain.OperationType;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RequiredArgsConstructor
public class ShowAllOperationsCommand implements Command {

    private final OperationFacade operationFacade;
    private final CategoryFacade categoryFacade;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    public void execute() {
        List<Operation> operations = operationFacade.getAllOperations();
        if (operations.isEmpty()) {
            System.out.println("Нет операций");
            return;
        }

        System.out.println("\n════ ВСЕ ОПЕРАЦИИ: ════");
        System.out.println("═".repeat(60));

        operations.stream()
                .sorted((o1, o2) -> o2.getDate().compareTo(o1.getDate()))
                .forEach(op -> {
                    String categoryName = "Без категории";
                    if (op.getCategoryId() != null) {
                        try {
                            categoryName = categoryFacade.getCategoryName(op.getCategoryId());
                        } catch (Exception e) {
                            categoryName = "ID: " + op.getCategoryId();
                        }
                    }

                    String sign = op.getType() == OperationType.INCOME ? "+" : "-";

                    System.out.printf("[%s] %s %s | %s | %s%n",
                            op.getDate().format(dateFormatter),
                            sign + formatAmount(op.getAmount()),
                            categoryName,
                            op.getType(),
                            op.getDescription().isEmpty() ? "" : "(" + op.getDescription() + ")"
                    );
                });

        System.out.println("═".repeat(60));
        System.out.println("Всего операций: " + operations.size());
    }

    private String formatAmount(java.math.BigDecimal amount) {
        return String.format("%,.2f ₽", amount);
    }

    @Override
    public String getDescription() {
        return "Все операции";
    }

    @Override
    public boolean isExit() {
        return false;
    }
}