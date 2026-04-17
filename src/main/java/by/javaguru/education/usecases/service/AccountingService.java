package by.javaguru.education.usecases.service;

import by.javaguru.education.usecases.dto.BudgetAllocationCreateDto;
import by.javaguru.education.usecases.dto.BudgetAllocationResponseDto;

public interface AccountingService {

    BudgetAllocationResponseDto allocateBudget(BudgetAllocationCreateDto allocationBudgetRequestDto);
}
