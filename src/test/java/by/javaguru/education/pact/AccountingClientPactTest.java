package by.javaguru.education.pact;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import by.javaguru.education.annotation.RemoteClientTest;
import by.javaguru.education.api.exception.accounting.AccountingBadRequestException;
import by.javaguru.education.config.AccountingFeignConfig;
import by.javaguru.education.usecases.client.AccountingClient;
import by.javaguru.education.usecases.client.feignclient.AccountingFeignClient;
import by.javaguru.education.usecases.dto.BudgetRequestDto;
import by.javaguru.education.usecases.dto.BudgetResponseDto;
import java.math.BigDecimal;
import lombok.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.FeignClientBuilder;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@RemoteClientTest // Build Spring Context only with components we need for the test
@PactTestFor(providerName = "jdmik17.amialton.accounting.service")
@ExtendWith(PactConsumerTestExt.class)
@Import(AccountingFeignConfig.class)
public class AccountingClientPactTest {

    public static final String CONSUMER_NAME = "jdmik17.amialton.education.service";

    private AccountingClient accountingClient;

    @Autowired
    private FeignClientBuilder feignClientBuilder;

    private final String path = "/api/v1/accounting/allocation";

    @BeforeEach
    void setup(@NonNull MockServer mockServer) {
        accountingClient = feignClientBuilder
                .forType(AccountingFeignClient.class, "accounting-service")
                .url(mockServer.getUrl())
                .build(); // You can access the Pact Mock-Server url hier,
        // which is now used by accountingClient to send the http-requests to
        // (not to the real Accounting-service)
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createBudgetRequestSuccess(
            @NonNull PactDslWithProvider builder) { // Instructions for the Pact-server:
        return builder.given("Provider is ready to create a new budget request")
                .uponReceiving("A valid request to create a new budget request")
                .path(path)
                .method(HttpMethod.POST.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> body.numberType("requestId", 1) // if you get this JSON
                                .stringType("type", "education")
                                .numberType("budget", 1234))
                        .build())
                .willRespondWith()
                .status(HttpStatus.CREATED.value())
                .body(newJsonBody((body) -> body.numberType("id", 1) // send me this JSON back
                                .numberType("requestId", 1)
                                .booleanType("allocated", true))
                        .build())
                .toPact(V4Pact.class);
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createBudgetRequestFailed(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is NOT ready to create a new budget request")
                .uponReceiving("A valid request to create a new budget request")
                .path(path)
                .method(HttpMethod.POST.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> body.numberType("requestId", 1)
                                .stringType("type", "education")
                                .numberType("budget", 1234))
                        .build())
                .willRespondWith()
                .status(HttpStatus.CREATED.value())
                .body(newJsonBody((body) -> body.numberType("id", 1)
                                .numberType("requestId", 1)
                                .booleanType("allocated", false))
                        .build())
                .toPact(V4Pact.class);
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createBudgetRequestBadRequest(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is ready to create a new budget request")
                .uponReceiving("An invalid request to create a new budget request")
                .path(path)
                .method(HttpMethod.POST.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> body.numberType("requestId", 1)
                                .stringType("type", "education")
                                .nullValue("budget"))
                        .build())
                .willRespondWith()
                .status(HttpStatus.BAD_REQUEST.value())
                .body(newJsonBody((body) -> body.stringType("message", "Budget must not be null")
                                .integerType("status", 400)
                                .numberType("timestamp", 1772049764696L))
                        .build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "createBudgetRequestSuccess") // Hier starts the Pact a small HTTP-Server
    void createBudgetRequestShouldReturnCreatedWhenValidRequest() {
        // Given
        var budgetRequest = BudgetRequestDto.builder() // Pact takes the request dto and converts it into a JSON
                .requestId(1L) // and sends it per real HTTP-request to the Pact Mock-Server
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();
        var budgetResponse =
                BudgetResponseDto.builder().id(1L).requestId(1L).allocated(true).build();

        // When
        var result = accountingClient.allocateBudget(
                budgetRequest); // When accountingClient executes allocateBudget(budgetRequest)
        // the client sends a real http-request, but not to the Internet,
        // but directly to the url of the Pact Mock-Service
        // which is set in @BeforeEach with mockServer.getUrl()

        // Then
        assertThat(result).isEqualTo(budgetResponse); // Now Pact has the instructions-JSON and the JSON which was
    } // created out of the request-dto, so it can compare them

    // and see if the url is right, if the dto-JSON was created correctly and so on
    @Test
    @PactTestFor(pactMethod = "createBudgetRequestFailed") // In case everything was fine Pact sends back the
    // .willRespondWith()-JSON we've defined earlier
    void createBudgetRequestShouldReturnNotCreatedWhenInvalidRequest() { // When something is wrong, it
        // sends a
        // 500-error
        // Given
        var budgetRequest = BudgetRequestDto.builder() // My Java code gets the response-JSON from the Pact Mock-Server
                .requestId(1L) // in form of the JSON I defined in the @Pact-method and converts it to a
                // BudgetAllocationResponseDto
                .type("education")
                .budget(BigDecimal.valueOf(1234))
                .build();
        var budgetResponse = BudgetResponseDto.builder()
                .id(1L)
                .requestId(1L)
                .allocated(false)
                .build();

        // When
        var result = accountingClient.allocateBudget(budgetRequest);

        // Then
        assertThat(result).isEqualTo(budgetResponse); // Hier we prove that the response dto we got returned from the
    } // accountingClient.allocateBudget(budgetRequest)-method is equivalent to

    // budgetResponse we initialized in the
    // createBudgetRequestShouldReturnNotCreatedWhenInvalidRequest()
    @Test
    @PactTestFor(pactMethod = "createBudgetRequestBadRequest")
    void createBudgetRequestShouldThrowExceptionWhenInvalidRequest() {
        // Given
        var budgetRequest = BudgetRequestDto.builder()
                .requestId(1L)
                .type("education")
                .budget(null)
                .build();

        // When & Then
        assertThrows(AccountingBadRequestException.class, () -> accountingClient.allocateBudget(budgetRequest));
    }
}
