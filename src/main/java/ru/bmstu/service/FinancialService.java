package ru.bmstu.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.bmstu.facade.BankAccountFacade;
import ru.bmstu.facade.CategoryFacade;
import ru.bmstu.facade.OperationFacade;
import ru.bmstu.facade.AnalyticsFacade;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinancialService {

    private final BankAccountFacade bankAccountFacade;
    private final CategoryFacade categoryFacade;
    private final OperationFacade operationFacade;
    private final AnalyticsFacade analyticsFacade;

    public BankAccountFacade accounts() {
        return bankAccountFacade;
    }

    public CategoryFacade categories() {
        return categoryFacade;
    }

    public OperationFacade operations() {
        return operationFacade;
    }

    public AnalyticsFacade analytics() {
        return analyticsFacade;
    }
}