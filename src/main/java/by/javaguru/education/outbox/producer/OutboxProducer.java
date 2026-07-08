package by.javaguru.education.outbox.producer;

import by.javaguru.education.outbox.StatusService;
import by.javaguru.jdmik17.common.outbox.OutboxCommand;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class OutboxProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final StatusService statusService;
    private final MeterRegistry meterRegistry;

    @Value("${app.kafka-topics.outbox-topic}")
    private String topicName;

    public CompletableFuture<SendResult<String, Object>> sendCommand(String messageId, OutboxCommand command) {

        log.info("Sending {} to topic {}", command, topicName);

        ProducerRecord<String, Object> record = new ProducerRecord<>(topicName, messageId, command);

        return kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex == null) {
                statusService.success(command.id());

                log.info(
                        "Message with Id: {} sent to {}-topic, partition: {}",
                        messageId,
                        topicName,
                        result.getRecordMetadata().partition());
            } else {
                statusService.fail(command.id());

                log.error("Failed to send message with Id: {}", messageId, ex);
                meterRegistry
                        .counter("Kafka_send_errors_total", "topic", topicName, "error_type", ex.getMessage())
                        .increment();
            }
        });
    }
}
