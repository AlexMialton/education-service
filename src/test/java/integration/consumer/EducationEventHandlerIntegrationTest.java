package integration.consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import annotations.KafkaIntegrationTest;
import by.javaguru.education.kafka.handler.EducationCommandHandler;
import by.javaguru.education.usecases.service.EducationService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.saga.StatusChangeCommand;
import by.javaguru.jdmik17.common.util.KafkaKeyUtils;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.shaded.org.awaitility.Awaitility;

@SpringBootTest(
        properties = {
            "EDUCATION_TOPIC=jdmik17.education.inbox",
            "spring.main.allow-bean-definition-overriding=true",
            "spring.kafka.consumer.properties.spring.json.value.default.type=by.javaguru.jdmik17.common.saga.StatusChangeCommand"
        })
@Import(EducationCommandHandler.class)
@KafkaIntegrationTest
public class EducationEventHandlerIntegrationTest {

    private final int MESSAGE_TIMEOUT_MS = 5000;
    private final int POLLING_INTERVAL_MS = 100;

    @Value("${app.kafka-topics.education-topic.name}")
    private String educationTopic;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ConsumerFactory<String, Object> consumerFactory;

    @MockitoSpyBean // monitors the actual bean and can give us the information about the calls etc.
    private EducationCommandHandler educationCommandHandler;

    @MockitoBean // this one just creates a mock of the bean
    private EducationService educationService;

    @MockitoBean(answers = RETURNS_DEEP_STUBS)
    private MeterRegistry meterRegistry;

    @Test
    void educationCommandHandler_should_be_called_when_StatusChangeCommand_is_sent_to_education_topic() {

        // given
        var command = StatusChangeCommand.builder()
                .withRequestId(1L)
                .withType(ServiceName.EDUCATION.name())
                .withStatus(RequestStatus.CREATED)
                .build();
        String messageKey = KafkaKeyUtils.buildKey(command.requestId(), "education");

        // when
        kafkaTemplate.send(educationTopic, messageKey, command);

        // then
        Awaitility.await() // wait until the message sent from the kafkaTemplate has reached the inbox topic
                .atMost(Duration.ofMillis(MESSAGE_TIMEOUT_MS))
                .pollInterval(Duration.ofMillis(POLLING_INTERVAL_MS))
                .untilAsserted(
                        () -> { // wait until a certain event happens, but maximum 5 sec
                            verify(educationCommandHandler, times(1))
                                    .handleStatusChangeCommand(command, messageKey, "traceId");
                            verify(educationService, times(1)).updateStatus(command, "traceId");
                        });

        checkIfMessageIsNotInDltTopic(educationTopic + "-DLT");
    }

    private void checkIfMessageIsNotInDltTopic(String topic) {
        try (var consumer = consumerFactory.createConsumer()) {
            consumer.subscribe(List.of(topic));
            var records = KafkaTestUtils.getRecords(consumer, Duration.ofMillis(MESSAGE_TIMEOUT_MS));
            assertThat(records.count()).isEqualTo(0);
        }
    }
}
