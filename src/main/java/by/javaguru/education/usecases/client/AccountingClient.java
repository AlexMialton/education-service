package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;
import org.springframework.web.bind.annotation.PostMapping;

public interface AccountingClient {

    @PostMapping("/api/v1/accounting/allocation")
    BudgetResponseDto allocateBudget(BudgetRequestDto allocationBudgetRequestDto);
}
