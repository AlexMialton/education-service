package integration.producer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;

import annotations.KafkaIntegrationTest;
import by.javaguru.education.kafka.producer.AccountingProducer;
import by.javaguru.education.usecases.service.AccountingService;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationCommand;
import io.micrometer.core.instrument.MeterRegistry;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(AccountingProducer.class)
@KafkaIntegrationTest
public class AccountingProducerIntegrationTest {

    private final int MESSAGE_TIMEOUT_MS = 5000; // wait 5 sec before reading the message from a topic

    @Value("${app.kafka-topics.accounting-topic.name}")
    private String accountingTopic;

    @Autowired
    private AccountingProducer accountingProducer;

    @MockitoBean
    private AccountingService accountingService;

    @Autowired
    private ConsumerFactory<String, Object> consumerFactory;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean(answers = RETURNS_DEEP_STUBS)
    private MeterRegistry meterRegistry;

    @Test
    void BudgetAllocationCommand_should_be_sent_to_accounting_topic() {
        // given
        var command = BudgetAllocationCommand.builder()
                .withRequestId(1L)
                .withType("education")
                .withBudget(BigDecimal.valueOf(1234))
                .build();

        // when
        accountingService.allocateBudget(command);

        // then
        kafkaTemplate.executeInTransaction(_ -> accountingProducer.sendCommand("1_education", command));
        try (var consumer = consumerFactory.createConsumer()) {
            consumer.subscribe(List.of(accountingTopic));
            var record =
                    KafkaTestUtils.getSingleRecord(consumer, accountingTopic, Duration.ofMillis(MESSAGE_TIMEOUT_MS));
            assertThat(record.key()).isEqualTo("1_education");
            assertThat(record.value()).isEqualTo(command);
        }
    }
}
