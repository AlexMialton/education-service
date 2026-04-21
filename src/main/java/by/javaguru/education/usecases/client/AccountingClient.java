package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;

public interface AccountingClient {

    BudgetResponseDto allocateBudget(BudgetRequestDto allocationBudgetRequestDto);
}
