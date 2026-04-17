package by.javaguru.education.usecases.client.impl;

import by.javaguru.education.usecases.client.AccountingClient;
import by.javaguru.education.usecases.dto.BudgetAllocationCreateDto;
import by.javaguru.education.usecases.dto.BudgetAllocationResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountingClientImpl implements AccountingClient {
    // ToDo: implement the real client
    @Override
    public BudgetAllocationResponseDto allocateBudget(BudgetAllocationCreateDto requestDto) {
        return new BudgetAllocationResponseDto(1L, 1L, true);
    }
}
