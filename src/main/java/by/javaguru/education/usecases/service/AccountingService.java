package by.javaguru.education.usecases.service;

import by.javaguru.jdmik17.common.accounting.BudgetAllocationCommand;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationEvent;

public interface AccountingService {

    void allocateBudget(BudgetAllocationCommand command);

    void processAccountingEvent(BudgetAllocationEvent event);
}
