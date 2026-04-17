package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.BudgetAllocationCreateDto;
import by.javaguru.education.usecases.dto.BudgetAllocationResponseDto;

public interface AccountingClient {

    BudgetAllocationResponseDto allocateBudget(BudgetAllocationCreateDto allocationBudgetRequestDto);
}
