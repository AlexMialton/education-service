package by.javaguru.education.kafka.producer;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseProducer<T> {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final MeterRegistry meterRegistry;

    protected abstract String getTopicName();

    protected abstract String getCommandLabel();

    public void sendCommand(String messageId, T command) {
        log.info("Sending {} with data: {}", getCommandLabel(), command);

        kafkaTemplate.send(getTopicName(), messageId, command).whenComplete((result, ex) -> {
            if (ex == null) {
                log.info(
                        "{} sent to partition: {}",
                        getCommandLabel(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to send {}", getCommandLabel(), ex);
                meterRegistry
                        .counter("Kafka_send_errors_total", "topic", getTopicName(), "error_type", ex.getMessage())
                        .increment();
            }
        });
    }
}
