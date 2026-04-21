package by.javaguru.education.usecases.client.impl;

import by.javaguru.education.api.exeption.AccountingServiceException;
import by.javaguru.education.usecases.client.AccountingClient;
import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountingRestClient implements AccountingClient {

    @Value("${remote.accounting-service.base-url}")
    @Setter // for testing
    public String accountingServiceBaseUrl;

    private final RestTemplate restTemplate;

    @Override
    public BudgetResponseDto allocateBudget(BudgetRequestDto requestDto) {
        try {
            var response = restTemplate.postForEntity(
                    accountingServiceBaseUrl + "/api/v1/accounting/allocation", requestDto, BudgetResponseDto.class);
            log.debug("Budget allocation request was created: {}", response);
            return Optional.ofNullable(response.getBody())
                    .orElseThrow(() -> new AccountingServiceException("Accounting service returned an empty body."));

        } catch (HttpClientErrorException e) {
            log.error(
                    "Client error calling Accounting service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AccountingServiceException("Invalid request: " + e.getResponseBodyAsString());

        } catch (HttpServerErrorException e) {
            log.error("Server error from Accounting service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AccountingServiceException("Accounting service is having internal issues.");

        } catch (RestClientException e) {
            log.warn("Creation of a budget allocation request failed: {}", e.getMessage());
            throw new AccountingServiceException("Accounting service unavailable: " + e.getMessage());
        }
    }
}
