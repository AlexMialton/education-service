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
import by.javaguru.education.api.exception.resources.ResourcesBadRequestException;
import by.javaguru.education.config.ResourcesFeignConfig;
import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.client.feignclient.ResourcesFeignClient;
import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import java.time.LocalDate;
import java.util.UUID;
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

@RemoteClientTest
@PactTestFor(providerName = "jdmik17.amialton.resources.service")
@ExtendWith(PactConsumerTestExt.class)
@Import(ResourcesFeignConfig.class)
public class ResourcesClientPactTest {
    public static final String CONSUMER_NAME = "jdmik17.amialton.education.service";

    private ResourcesClient resourcesClient;

    @Autowired
    private FeignClientBuilder feignClientBuilder;

    private final String path = "/api/v1/resources/check";

    @BeforeEach
    void setup(@NonNull MockServer mockServer) {
        resourcesClient = feignClientBuilder
                .forType(ResourcesFeignClient.class, "resources-service")
                .url(mockServer.getUrl())
                .build();
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createResourcesRequestSuccess(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is ready to create a new availability check request")
                .uponReceiving("A valid request to create a new availability check request")
                .path(path)
                .method(HttpMethod.POST.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> body.numberType("requestId", 1)
                                .stringType("type", "education")
                                .stringType("name", "Bob")
                                .stringType("surname", "The Builder")
                                .stringType("cvUuid", "3fa85f64-5717-4562-b3fc-2c963f66afa6")
                                .stringType("periodFrom", "2026-08-01")
                                .stringType("periodTo", "2026-09-01"))
                        .build())
                .willRespondWith()
                .status(HttpStatus.CREATED.value())
                .body(newJsonBody((body) -> body.numberType("id", 1)
                                .numberType("requestId", 1)
                                .booleanType("passed", true))
                        .build())
                .toPact(V4Pact.class);
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createResourcesRequestFailed(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is NOT ready to create a new availability check request")
                .uponReceiving("A valid request to create a new availability check request")
                .path(path)
                .method(HttpMethod.POST.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> body.numberType("requestId", 1)
                                .stringType("type", "education")
                                .stringType("name", "Bob")
                                .stringType("surname", "The Builder")
                                .stringType("cvUuid", "3fa85f64-5717-4562-b3fc-2c963f66afa6")
                                .stringType("periodFrom", "2026-08-01")
                                .stringType("periodTo", "2026-09-01"))
                        .build())
                .willRespondWith()
                .status(HttpStatus.CREATED.value())
                .body(newJsonBody((body) -> body.numberType("id", 1)
                                .numberType("requestId", 1)
                                .booleanType("passed", false))
                        .build())
                .toPact(V4Pact.class);
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createResourcesRequestBadRequest(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is ready to create a new availability check request")
                .uponReceiving("An invalid request to create a new availability check request")
                .path(path)
                .method(HttpMethod.POST.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> body.numberType("requestId", 1)
                                .stringType("type", "education")
                                .stringType("name", "Bob")
                                .nullValue("surname")
                                .stringType("cvUuid", "3fa85f64-5717-4562-b3fc-2c963f66afa6")
                                .stringType("periodFrom", "2026-08-01")
                                .stringType("periodTo", "2026-09-01"))
                        .build())
                .willRespondWith()
                .status(HttpStatus.BAD_REQUEST.value())
                .body(newJsonBody((body) -> body.stringType("message", "Employee's surname must not be null")
                                .integerType("status", 400)
                                .numberType("timestamp", 1772049764696L))
                        .build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "createResourcesRequestSuccess")
    void createResourcesRequestShouldReturnCreatedWhenValidRequest() {
        // Given
        var availabilityRequest = AvailabilityRequestDto.builder()
                .requestId(1L)
                .type("education")
                .name("Bob")
                .surname("The Builder")
                .periodFrom(LocalDate.of(2026, 8, 1))
                .periodTo(LocalDate.of(2026, 9, 1))
                .cvUuid(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .build();
        var availabilityResponse = AvailabilityResponseDto.builder()
                .id(1L)
                .requestId(1L)
                .passed(true)
                .build();

        // When
        var result = resourcesClient.checkResources(availabilityRequest);

        // Then
        assertThat(result).isEqualTo(availabilityResponse);
    }

    @Test
    @PactTestFor(pactMethod = "createResourcesRequestFailed")
    void createResourcesRequestShouldReturnNotCreatedWhenInvalidRequest() {
        // Given
        var availabilityRequest = AvailabilityRequestDto.builder()
                .requestId(1L)
                .type("education")
                .name("Bob")
                .surname("The Builder")
                .periodFrom(LocalDate.of(2026, 8, 1))
                .periodTo(LocalDate.of(2026, 9, 1))
                .cvUuid(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .build();
        var availabilityResponse = AvailabilityResponseDto.builder()
                .id(1L)
                .requestId(1L)
                .passed(false)
                .build();

        // When
        var result = resourcesClient.checkResources(availabilityRequest);

        // Then
        assertThat(result).isEqualTo(availabilityResponse);
    }

    @Test
    @PactTestFor(pactMethod = "createResourcesRequestBadRequest")
    void createResourcesRequestShouldThrowExceptionWhenInvalidRequest() {
        // Given
        var availabilityRequest = AvailabilityRequestDto.builder()
                .requestId(1L)
                .type("education")
                .name("Bob")
                .surname(null)
                .periodFrom(LocalDate.of(2026, 8, 1))
                .periodTo(LocalDate.of(2026, 9, 1))
                .cvUuid(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .build();

        // When & Then
        assertThrows(ResourcesBadRequestException.class, () -> resourcesClient.checkResources(availabilityRequest));
    }
}
