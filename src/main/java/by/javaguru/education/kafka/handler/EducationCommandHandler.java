package by.javaguru.education.kafka.handler;

import by.javaguru.education.usecases.service.EducationService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.education.interfaces.StatusUpdateCommand;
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
@KafkaListener(topics = "${app.kafka-topics.education-topic.name}")
public class EducationCommandHandler {

    private final EducationService educationService;

    @KafkaHandler
    public void handleCommand(
            @Payload StatusUpdateCommand command, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info(
                "Received {} with key: {}, requestId: {}",
                command.getClass().getSimpleName(),
                messageKey,
                command.requestId());
        educationService.updateStatus(command.requestId(), RequestStatus.APPROVED);
        log.info("Processed {}} for requestId: {}", command.getClass().getSimpleName(), command.requestId());
    }
}
