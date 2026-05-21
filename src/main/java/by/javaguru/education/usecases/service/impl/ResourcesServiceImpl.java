package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.outbox.OutboxService;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.ResourcesService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.resources.ResourcesCheckEvent;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourcesServiceImpl implements ResourcesService {

    private final EducationRepository educationRepository;
    private final EducationMapper educationMapper;
    private final OutboxService outboxService;

    private static final String TYPE = ServiceName.EDUCATION.toString().toLowerCase(Locale.ROOT);

    @Override
    @Transactional
    public void processResourcesEvent(ResourcesCheckEvent event) {

        EducationRequest request = educationRepository
                .findById(event.requestId())
                .orElseThrow(() -> new NotFoundException("Request not found for ID: " + event.requestId()));

        if (request.getStatus() != RequestStatus.BUDGET_ALLOCATED) {
            log.warn("Resources check process has been already started for request: {}", event.requestId());
            return;
        }

        if (event.passed()) {
            request.setStatus(RequestStatus.APPROVED);

        } else {
            log.warn("Resources check failed for request: {}", event.requestId());
            request.setStatus(RequestStatus.RESOURCES_FAILED);
        }
        educationRepository.save(request);
        outboxService.create(educationMapper.toNotificationCommand(request, TYPE), ServiceName.NOTIFICATION);
    }
}
