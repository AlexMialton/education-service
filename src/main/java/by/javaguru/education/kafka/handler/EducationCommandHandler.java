package by.javaguru.education.kafka.handler;

import by.javaguru.education.usecases.service.EducationService;
import by.javaguru.jdmik17.common.saga.StatusChangeCommand;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
@KafkaListener(topics = "${app.kafka-topics.education-topic}")
public class EducationCommandHandler {

    private final EducationService educationService;
    private final Tracer tracer;

    @KafkaHandler
    public void handleStatusChangeCommand(
            @Payload StatusChangeCommand command,
            @Header(KafkaHeaders.RECEIVED_KEY) String messageKey,
            @Header(value = "traceId", required = false) String traceId) {

        log.info(
                "Received {} with key: {}, requestId: {}, traceId: {}",
                command.getClass().getSimpleName(),
                messageKey,
                command.requestId(),
                traceId);

        if (traceId != null && tracer.currentSpan() != null) {
            tracer.currentSpan().tag("kafka.traceId", traceId);
        }

        educationService.updateStatus(command, traceId != null ? traceId : "unknown");
        log.info(
                "Processed {} for requestId: {} with traceId: {}",
                command.getClass().getSimpleName(),
                command.requestId(),
                traceId);
    }
}
