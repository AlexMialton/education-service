package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.accounting.AccountingBadRequestException;
import by.javaguru.education.api.exception.accounting.AccountingNotFoundException;
import by.javaguru.education.usecases.client.AccountingClient;
import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;
import by.javaguru.education.usecases.service.AccountingService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountingServiceImpl implements AccountingService {

    private final AccountingClient accountingClient;

    private static final String serviceName = "accounting-service";

    @Override
    @Retry(name = serviceName)
    @CircuitBreaker(
            name = serviceName,
            fallbackMethod =
                    "createAccountingFallback") // Fallback-method is triggered by any exception thrown from the method,
    // including those in the application.yml-ignore-exceptions list.

    public BudgetResponseDto allocateBudget(BudgetRequestDto allocationBudgetRequestDto) {
        var response = accountingClient.allocateBudget(allocationBudgetRequestDto);
        log.debug("Budget allocated: {}", response.allocated());

        return response;
    }

    // The Fallback method is called in case some errors happen on the side of the service we're trying to reach
    @Override
    public BudgetResponseDto createAccountingFallback(BudgetRequestDto dto, Throwable exception) {

        if (exception instanceof AccountingNotFoundException || exception instanceof AccountingBadRequestException) {
            throw (RuntimeException) exception; // otherwise the fallback method will be called on them
        }

        // Otherwise, it's a server error or open circuit, so return budgetAllocated = false
        log.warn("Fallback method called for allocateBudget {}", dto, exception);
        return BudgetResponseDto.builder().allocated(false).build();
    }
}
