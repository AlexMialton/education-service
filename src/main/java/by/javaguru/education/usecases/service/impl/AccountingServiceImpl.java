package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.kafka.producer.BaseProducer;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.AccountingService;
import by.javaguru.education.usecases.service.NotificationService;
import by.javaguru.education.usecases.service.ResourcesService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationCommand;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationEvent;
import by.javaguru.jdmik17.common.util.KafkaKeyUtils;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountingServiceImpl implements AccountingService {

    private final BaseProducer<BudgetAllocationCommand> accountingProducer;
    private final EducationRepository educationRepository;
    private final EducationMapper educationMapper;
    private final NotificationService notificationService;
    private final ResourcesService resourcesService;

    private static final String TYPE = ServiceName.EDUCATION.toString().toLowerCase(Locale.ROOT);

    @Override
    @Transactional
    public void processAccountingEvent(BudgetAllocationEvent event) {

        EducationRequest request = educationRepository
                .findById(event.requestId())
                .orElseThrow(() -> new NotFoundException("Request not found for ID: " + event.requestId()));

        // Idempotency: with status == CREATED we make sure it's the first time the message got to the consumer, and it
        // hasn't been processed yet.
        // This way no messages will be processed twice
        if (request.getStatus() != RequestStatus.CREATED) {
            log.warn("Budget allocation process has been already started for request: {}", event.requestId());
            return;
        }

        if (event.allocated()) {
            request.setStatus(RequestStatus.BUDGET_ALLOCATED);
            educationRepository.save(request);
            resourcesService.checkResources(educationMapper.toResourcesCommand(request, TYPE));

        } else {
            log.warn("Budget allocation failed for request: {}", event.requestId());
            request.setStatus(RequestStatus.BUDGET_FAILED);
            educationRepository.save(request);
            notificationService.sendNotificationCommand(educationMapper.toNotificationCommand(request, TYPE));
        }
    }

    @Override
    public void allocateBudget(BudgetAllocationCommand command) {

        String messageId = KafkaKeyUtils.buildKey(command.requestId(), TYPE);
        accountingProducer.sendCommand(messageId, command);
        log.debug("Allocate budget command sent: {}", command);
    }
}
