package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.usecases.client.AccountingClient;
import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;
import by.javaguru.education.usecases.service.AccountingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountingServiceImpl implements AccountingService {

    private final AccountingClient accountingClient; // inject over interface to allow different implementations

    @Override
    public BudgetResponseDto allocateBudget(BudgetRequestDto allocationBudgetRequestDto) {
        var response = accountingClient.allocateBudget(allocationBudgetRequestDto);
        log.debug("Budget allocated: {}", response.allocated());

        return response;
    }
}
