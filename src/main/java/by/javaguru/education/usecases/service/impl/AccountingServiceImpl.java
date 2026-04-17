package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.usecases.client.AccountingClient;
import by.javaguru.education.usecases.dto.BudgetAllocationCreateDto;
import by.javaguru.education.usecases.dto.BudgetAllocationResponseDto;
import by.javaguru.education.usecases.service.AccountingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountingServiceImpl implements AccountingService {

    private final AccountingClient accountingClient;

    @Override
    public BudgetAllocationResponseDto allocateBudget(BudgetAllocationCreateDto allocationBudgetRequestDto) {

        return accountingClient.allocateBudget(allocationBudgetRequestDto);
    }
}
