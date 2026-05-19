package integration.producer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;

import annotations.KafkaIntegrationTest;
import by.javaguru.education.kafka.producer.ResourcesProducer;
import by.javaguru.jdmik17.common.resources.ResourcesCheckCommand;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(ResourcesProducer.class)
@KafkaIntegrationTest
public class ResourcesProducerIntegrationTest {

    private final int MESSAGE_TIMEOUT_MS = 5000; // wait 5 sec before reading the message from a topic

    @Value("${app.kafka-topics.resources-topic.name}")
    private String resourcesTopic;

    @Autowired
    private ResourcesProducer resourcesProducer;

    @Autowired
    private ConsumerFactory<String, Object> consumerFactory;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean(answers = RETURNS_DEEP_STUBS)
    private MeterRegistry meterRegistry;

    @Test
    void ResourcesCheckCommand_should_be_sent_to_resources_topic() {
        // given
        var command = ResourcesCheckCommand.builder()
                .withRequestId(1L)
                .withType("education")
                .withPeriodFrom(LocalDate.of(2027, 1, 1))
                .withPeriodTo(LocalDate.of(2027, 2, 2))
                .withName("Name")
                .withSurname("Surname")
                .withCvUuid(UUID.randomUUID())
                .build();

        // when
        kafkaTemplate.executeInTransaction(_ -> resourcesProducer.sendCommand("1_education", command));

        // then
        try (var consumer = consumerFactory.createConsumer()) {
            consumer.subscribe(List.of(resourcesTopic));
            var record =
                    KafkaTestUtils.getSingleRecord(consumer, resourcesTopic, Duration.ofMillis(MESSAGE_TIMEOUT_MS));
            assertThat(record.key()).isEqualTo("1_education");
            assertThat(record.value()).isEqualTo(command);
        }
    }
}
