package by.javaguru.education.kafka.handler;

import by.javaguru.education.usecases.service.AccountingService;
import by.javaguru.education.usecases.service.ProfilerService;
import by.javaguru.education.usecases.service.ResourcesService;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationEvent;
import by.javaguru.jdmik17.common.profiler.ProfilerUpdateEducationEvent;
import by.javaguru.jdmik17.common.resources.ResourcesCheckEvent;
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
public class EducationEventHandler {

    private final AccountingService accountingService;
    private final ResourcesService resourcesService;
    private final ProfilerService profilerService;

    @KafkaHandler
    public void handleAllocateBudgetEvent(
            @Payload BudgetAllocationEvent event, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info("Received AccountingAllocateBudgetEvent with key: {}", messageKey);
        accountingService.processAccountingEvent(event);
        log.info("Processed AccountingAllocateBudgetEvent with key: {}", messageKey);
    }

    @KafkaHandler
    public void handleCheckResourcesEvent(
            @Payload ResourcesCheckEvent event, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info("Received ResourcesCheckEvent with key: {}", messageKey);
        resourcesService.processResourcesEvent(event);
        log.info("Processed ResourcesCheckEvent with key: {}", messageKey);
    }

    @KafkaHandler
    public void handleUpdateCvEvent(
            @Payload ProfilerUpdateEducationEvent event, @Header(KafkaHeaders.RECEIVED_KEY) String messageKey) {
        log.info("Received ProfilerUpdateEducationEvent with key: {}", messageKey);
        profilerService.processProfilerEvent(event);
        log.info("Processed ProfilerUpdateEducationEvent with key: {}", messageKey);
    }
}
