package by.javaguru.education.usecases.service;

import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;

public interface AccountingService {

    BudgetResponseDto allocateBudget(BudgetRequestDto allocationBudgetRequestDto);

    BudgetResponseDto createAccountingFallback(BudgetRequestDto dto, Throwable exception);
}
