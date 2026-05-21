package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.outbox.OutboxService;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.AccountingService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.accounting.BudgetAllocationEvent;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountingServiceImpl implements AccountingService {

    private final EducationRepository educationRepository;
    private final EducationMapper educationMapper;
    private final OutboxService outboxService;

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

            outboxService.create(educationMapper.toResourcesCommand(request, TYPE), ServiceName.RESOURCES);

        } else {
            log.warn("Budget allocation failed for request: {}", event.requestId());
            request.setStatus(RequestStatus.BUDGET_FAILED);
            educationRepository.save(request);

            outboxService.create(educationMapper.toNotificationCommand(request, TYPE), ServiceName.NOTIFICATION);
        }
    }
}
