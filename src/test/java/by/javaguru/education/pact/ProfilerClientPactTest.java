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
import by.javaguru.education.api.exception.profiler.ProfilerBadRequestException;
import by.javaguru.education.config.ProfilerFeignConfig;
import by.javaguru.education.usecases.client.ProfilerClient;
import by.javaguru.education.usecases.client.feignclient.ProfilerFeignClient;
import by.javaguru.education.usecases.dto.*;
import java.time.LocalDate;
import java.util.List;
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
@PactTestFor(providerName = "jdmik17.profiler-service")
@ExtendWith(PactConsumerTestExt.class)
@Import(ProfilerFeignConfig.class)
public class ProfilerClientPactTest {

    public static final String CONSUMER_NAME = "jdmik17.education-service";
    public static final UUID CV_UUID = UUID.fromString("a6343e92-7840-4786-b552-b213d82eddce");

    private ProfilerClient profilerClient;

    @Autowired
    private FeignClientBuilder feignClientBuilder;

    public static final String path = "/api/v1/cvs/" + CV_UUID + "/education";

    @BeforeEach
    void setup(@NonNull MockServer mockServer) {
        profilerClient = feignClientBuilder
                .forType(ProfilerFeignClient.class, "profiler-service")
                .url(mockServer.getUrl())
                .build();
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createCvUpdateSuccess(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is ready to create a new CV update request")
                .uponReceiving("A valid request to create a new CV update request")
                .path(path)
                .method(HttpMethod.PATCH.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> {
                            body.array("mainEducations", (arr) -> {});

                            body.minArrayLike("courses", 1, course -> {
                                course.numberType("sequenceNumber", 1);
                                course.date("periodFrom", "yyyy-MM-dd", LocalDate.of(2020, 1, 1));
                                course.date("periodTo", "yyyy-MM-dd", LocalDate.of(2020, 5, 1));
                                course.booleanType("presentTime", false);
                                course.stringType("school", "School Name");
                                course.stringType("courseName", "Course Name");
                                course.stringType("description", "Description");
                                course.stringType("certificateUrl", "http://example.com/link");
                            });
                        })
                        .build())
                .willRespondWith()
                .status(HttpStatus.CREATED.value())
                .body(newJsonBody((body) -> {
                            body.array("mainEducations", (arr) -> {});

                            body.minArrayLike("courses", 1, course -> {
                                course.numberType("sequenceNumber", 1);
                                course.date("periodFrom", "yyyy-MM-dd", LocalDate.of(2020, 1, 1));
                                course.date("periodTo", "yyyy-MM-dd", LocalDate.of(2020, 5, 1));
                                course.booleanType("presentTime", false);
                                course.stringType("school", "School Name");
                                course.stringType("courseName", "Course Name");
                                course.stringType("description", "Description");
                                course.stringType("certificateUrl", "http://example.com/link");
                            });
                        })
                        .build())
                .toPact(V4Pact.class);
    }

    @Pact(consumer = CONSUMER_NAME)
    public V4Pact createCvUpdateBadRequest(@NonNull PactDslWithProvider builder) {
        return builder.given("Provider is ready to create a new CV update request")
                .uponReceiving("An invalid request to create a new CV update request")
                .path(path)
                .method(HttpMethod.PATCH.name())
                .headers("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(newJsonBody((body) -> {
                            body.array("mainEducations", (arr) -> {});

                            body.minArrayLike("courses", 1, course -> {
                                course.numberType("sequenceNumber", 1);
                                course.date("periodFrom", "yyyy-MM-dd", LocalDate.of(2020, 1, 1));
                                course.date("periodTo", "yyyy-MM-dd", LocalDate.of(2040, 5, 1));
                                course.booleanType("presentTime", false);
                                course.stringType("school", "School Name");
                                course.stringType("courseName", "Course Name");
                                course.stringType("description", "Description");
                                course.stringType("certificateUrl", "http://example.com");
                            });
                        })
                        .build())
                .willRespondWith()
                .status(HttpStatus.BAD_REQUEST.value())
                .body(newJsonBody((body) -> body.stringType(
                                "courses[0].periodTo", "Date should not be later than current year + 2"))
                        .build())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "createCvUpdateSuccess")
    void createCvUpdateShouldReturnCreatedWhenValidRequest() {
        // Given
        var courses = CourseRequestDto.builder()
                .sequenceNumber(1)
                .periodFrom(LocalDate.of(2020, 1, 1))
                .periodTo(LocalDate.of(2020, 5, 1))
                .presentTime(false)
                .school("School Name")
                .courseName("Course Name")
                .description("Description")
                .certificateUrl("http://example.com/link")
                .build();

        var updateRequest = AddEducationInfoDto.builder()
                .mainEducations(List.of())
                .courses(List.of(courses))
                .build();

        var updateResponse = updateRequest;

        // When
        var result = profilerClient.updateCv(CV_UUID, updateRequest);

        // Then
        assertThat(result).isEqualTo(updateResponse);
    }

    @Test
    @PactTestFor(pactMethod = "createCvUpdateBadRequest")
    void createCvUpdateShouldThrowExceptionWhenInvalidRequest() {
        // Given
        var courses = CourseRequestDto.builder()
                .sequenceNumber(1)
                .periodFrom(LocalDate.of(2020, 1, 1))
                .periodTo(LocalDate.of(2040, 5, 1))
                .presentTime(false)
                .school("School Name")
                .courseName("Course Name")
                .description("Description")
                .certificateUrl("http://example.com")
                .build();

        var updateRequest = AddEducationInfoDto.builder()
                .mainEducations(List.of())
                .courses(List.of(courses))
                .build();

        // When & Then
        assertThrows(ProfilerBadRequestException.class, () -> profilerClient.updateCv(CV_UUID, updateRequest));
    }
}
