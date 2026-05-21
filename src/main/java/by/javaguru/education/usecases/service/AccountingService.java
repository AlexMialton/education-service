package by.javaguru.education.usecases.service;

import by.javaguru.jdmik17.common.accounting.BudgetAllocationEvent;

public interface AccountingService {

    void processAccountingEvent(BudgetAllocationEvent event);
}
