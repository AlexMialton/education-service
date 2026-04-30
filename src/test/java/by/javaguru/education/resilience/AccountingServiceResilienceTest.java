package by.javaguru.education.resilience;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;

import by.javaguru.education.annotation.RemoteClientTest;
import by.javaguru.education.api.exception.accounting.AccountingBadRequestException;
import by.javaguru.education.usecases.client.feignclient.AccountingFeignClient;
import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;
import by.javaguru.education.usecases.service.AccountingService;
import by.javaguru.education.usecases.service.impl.AccountingServiceImpl;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.ObjectMapper;

@RemoteClientTest
@EnableWireMock
@TestPropertySource(
        properties = {
            "remote.accounting-service.base-url=${wiremock.server.baseUrl}",
        })
@ImportAutoConfiguration({
    CircuitBreakerAutoConfiguration.class,
    RetryAutoConfiguration.class,
    AopAutoConfiguration.class,
    JacksonAutoConfiguration.class
})
@Import({AccountingServiceImpl.class})
@EnableFeignClients(clients = AccountingFeignClient.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccountingServiceResilienceTest {

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    private CircuitBreaker circuitBreaker;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoSpyBean // To be able to observe the bean in context, which methods are calling accountingService
    private AccountingService accountingService;

    private static final String BUDGET_ALLOCATION_PATH = "/api/v1/accounting/allocation";

    @BeforeAll
    void init() {
        circuitBreaker = circuitBreakerRegistry.circuitBreaker("accounting-service");
    }

    @BeforeEach // Reset the CircuitBreaker before each test, so that the counter doesn't continue to run
    void reset() {
        circuitBreaker.reset();
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void shouldRetry3timesOnFailure() {
        // Given
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(1L)
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();
        var budgetResponse =
                BudgetResponseDto.builder().id(1L).requestId(1L).allocated(true).build();

        // Using Scenarios to simulate 2 Failures, 1 Success
        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .inScenario("Retry Success")
                .whenScenarioStateIs(Scenario.STARTED)
                .willSetStateTo("First Attempt Failed")
                .willReturn(serverError()));

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .inScenario("Retry Success")
                .whenScenarioStateIs("First Attempt Failed")
                .willSetStateTo("Second Attempt Failed")
                .willReturn(serverError()));

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .inScenario("Retry Success")
                .whenScenarioStateIs("Second Attempt Failed")
                .willReturn(okJson(objectMapper.writeValueAsString(budgetResponse))));

        // When
        var result = accountingService.allocateBudget(budgetRequest);

        // Then
        assertThat(result).isEqualTo(budgetResponse);
    }

    @Test
    void shouldCallFallBackMethodOnError() {
        // Given
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(1L)
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH)).willReturn(serverError()));

        // When
        accountingService.allocateBudget(budgetRequest);

        // Then
        Mockito.verify(accountingService, times(1))
                .createAccountingFallback(ArgumentMatchers.eq(budgetRequest), ArgumentMatchers.any(Throwable.class));
    }

    @DisplayName("FAIL-FAIL = OPEN")
    @Test
    void shouldOpenCircuitBreakerAfter2Failures() {
        // Given
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(1L)
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH)).willReturn(serverError()));

        // When
        // 2 failures make CircuitBreaker go on OPEN (min. number of calls = 2, failure-rate-threshold = 50%)
        for (int i = 0; i < 2; i++) {
            accountingService.allocateBudget(budgetRequest);
        }

        // Then
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        verify(
                6,
                postRequestedFor(urlEqualTo(BUDGET_ALLOCATION_PATH))); // 6 because of 3 retries after each failure-call
    }

    @DisplayName("OK-OK-FAIL = CLOSED")
    @Test
    void shouldStayClosedWhenErrorsAreWithinThreshold() {
        // Given
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(1L)
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();
        var budgetResponse =
                BudgetResponseDto.builder().id(1L).requestId(1L).allocated(true).build();

        // Scenario
        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .inScenario("Flaky Network")
                .whenScenarioStateIs(Scenario.STARTED)
                .willSetStateTo("Step 2")
                .willReturn(okJson(objectMapper.writeValueAsString(budgetResponse)))); // OK

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .inScenario("Flaky Network")
                .whenScenarioStateIs("Step 2")
                .willSetStateTo("Step 3")
                .willReturn(okJson(objectMapper.writeValueAsString(budgetResponse)))); // OK

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .inScenario("Flaky Network")
                .whenScenarioStateIs("Step 3")
                .willReturn(serverError())); // FAILED

        // When & Then
        assertThat(accountingService.allocateBudget(budgetRequest).allocated()).isTrue(); // Step 1 -OK
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        assertThat(accountingService.allocateBudget(budgetRequest).allocated()).isTrue(); // Step 2 -OK
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        assertThat(accountingService.allocateBudget(budgetRequest).allocated()).isFalse(); // Step 3 -FAIL
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @DisplayName("Slow Response")
    @Test
    void shouldOpenCircuitBreakerOnSlowResponse() {
        // Given
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(1L)
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();
        var budgetResponse =
                BudgetResponseDto.builder().id(1L).requestId(1L).allocated(true).build();
        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH))
                .willReturn(
                        okJson(objectMapper.writeValueAsString(budgetResponse)).withFixedDelay(3_000)));

        // When
        // 2 failures make CircuitBreaker go on OPEN (min. number of calls = 2, failure-rate-threshold = 50%)
        for (int i = 0; i < 2; i++) {
            accountingService.allocateBudget(budgetRequest);
        }

        // Then
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        verify(2, postRequestedFor(urlEqualTo(BUDGET_ALLOCATION_PATH)));
    }

    @Test
    void shouldNotRetryOrCallCircuitBreakerOnClientError() {
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(-1L)
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();

        stubFor(post(urlEqualTo(BUDGET_ALLOCATION_PATH)).willReturn(badRequest()));

        assertThrows(AccountingBadRequestException.class, () -> {
            accountingService.allocateBudget(budgetRequest);
        });

        // Verify the Circuit Breaker ignored the exception (count is still 0)
        assertThat(circuitBreaker.getMetrics().getNumberOfFailedCalls()).isZero();

        // Verify it only tried ONCE (no retries)
        verify(1, postRequestedFor(urlEqualTo(BUDGET_ALLOCATION_PATH)));
    }
}
