package by.javaguru.education.kafka.handler;

import by.javaguru.education.usecases.service.EducationService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.education.EducationApproveRequestCommand;
import by.javaguru.jdmik17.common.education.EducationRejectRequestCommand;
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
    public void handleApproveRequest(
            @Payload EducationApproveRequestCommand command, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info(
                "Received EducationApproveRequestCommand with key: {}, requestId: {}", messageKey, command.requestId());
        educationService.handleCommand(command.requestId(), RequestStatus.APPROVED);
        log.info("Processed EducationApproveRequestCommand for requestId: {}", command.requestId());
    }

    @KafkaHandler
    public void handleRejectRequest(
            @Payload EducationRejectRequestCommand command, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info("Received EducationRejectRequestCommand with key: {}, requestId: {}", messageKey, command.requestId());
        educationService.handleCommand(command.requestId(), RequestStatus.REJECTED);
        log.info("Processed EducationRejectRequestCommand for requestId: {}", command.requestId());
    }

    @KafkaHandler
    public void handleFinishRequest(
            @Payload EducationRejectRequestCommand command, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info("Received EducationFinishRequestCommand with key: {}, requestId: {}", messageKey, command.requestId());
        educationService.handleCommand(command.requestId(), RequestStatus.FINISHED);
        log.info("Processed EducationFinishRequestCommand for requestId: {}", command.requestId());
    }
}
