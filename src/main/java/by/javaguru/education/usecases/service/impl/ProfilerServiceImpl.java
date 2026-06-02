package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.outbox.OutboxService;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.ProfilerService;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.profiler.ProfilerUpdateEducationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfilerServiceImpl implements ProfilerService {

    private final EducationMapper educationMapper;
    private final EducationRepository repository;
    private final OutboxService outboxService;

    private static final String TYPE = ServiceName.EDUCATION.name();

    @Transactional
    @Override
    public void processProfilerEvent(ProfilerUpdateEducationEvent event) {

        var request = repository
                .findById(event.requestId())
                .orElseThrow(() -> new NotFoundException("Request not found for ID: " + event.requestId()));

        if (request.getStatus() != RequestStatus.SUCCESS) {
            log.info("CV has been already updated for request {}", request.getId());
            return;
        }

        request.setStatus(RequestStatus.FINISHED);
        repository.save(request);

        outboxService.create(educationMapper.toNotificationCommand(request, TYPE), ServiceName.NOTIFICATION);
    }
}
