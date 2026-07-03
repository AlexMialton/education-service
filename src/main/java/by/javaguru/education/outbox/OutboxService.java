package by.javaguru.education.outbox;

import static by.javaguru.jdmik17.common.ServiceName.EDUCATION;

import by.javaguru.education.outbox.model.Outbox;
import by.javaguru.education.outbox.producer.OutboxProducer;
import by.javaguru.education.outbox.repository.OutboxRepository;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.education.EducationEvent;
import by.javaguru.jdmik17.common.outbox.OutboxStatus;
import by.javaguru.jdmik17.common.util.KafkaKeyUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final OutboxProducer outboxProducer;
    private final ObjectMapper objectMapper;
    private final OutboxMapper outboxMapper;

    private static final int LIMIT = 10;

    private static final ServiceName APP_NAME = EDUCATION;

    public void processNew() {

        List<Outbox> recordsToProcess = outboxRepository.updateToPending(LIMIT);
        log.info("Found {} outbox records to process", recordsToProcess.size());

        if (recordsToProcess.isEmpty()) return;

        sendBatchToKafka(recordsToProcess);
    }

    public void processFailedAndPending() {

        List<Outbox> recordsToProcess = outboxRepository.findPendingAndFailed(LIMIT);

        sendBatchToKafka(recordsToProcess);
    }

    public void create(EducationEvent event, ServiceName type, String traceId) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            Outbox outbox = Outbox.builder()
                    .requestId(event.requestId())
                    .payload(payload)
                    .targetServiceType(type)
                    .sourceServiceType(APP_NAME)
                    .status(OutboxStatus.NEW)
                    .statusChangeTime(Instant.now())
                    .failCount(0)
                    .traceId(traceId)
                    .build();

            outboxRepository.save(outbox);
            log.info("Outbox record created for type [{}] with ID: {} and traceId: {}", type, outbox.getId(), traceId);

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize outbox command to JSON string", e);
        }
    }

    private void sendBatchToKafka(List<Outbox> recordsToProcess) {
        for (Outbox record : recordsToProcess) {
            String messageId = KafkaKeyUtils.buildKey(
                    record.getRequestId(), APP_NAME.name().toLowerCase(Locale.ROOT));
            outboxProducer.sendCommand(
                    messageId, outboxMapper.toOutboxCommand(record, Instant.now()), record.getTraceId());
            log.info("Outbox record with ID: {} was sent to Kafka", record.getId());
        }
    }
}
