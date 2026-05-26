package by.javaguru.education.usecases.service;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.StatusUpdateDto;
import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.outbox.OutboxService;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.education.EducationApproveRequestCommand;
import by.javaguru.jdmik17.common.education.EducationFinishRequestCommand;
import by.javaguru.jdmik17.common.education.EducationRejectRequestCommand;
import by.javaguru.jdmik17.common.education.EducationRequestCreatedEvent;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationServiceImpl implements EducationService {

    private final EducationRepository repository;
    private final EducationMapper educationMapper;
    private final OutboxService outboxService;

    private static final String TYPE = ServiceName.EDUCATION.name();

    @Override
    @Transactional
    public EducationRequestCreatedEvent create(EducationRequestDto dto) {

        EducationRequest newRequest = educationMapper.toEntity(dto);
        newRequest.setStatus(RequestStatus.CREATED);

        repository.save(newRequest);
        log.debug("The request with the Id {} was saved", newRequest.getId());

        var event = educationMapper.toEducationRequestCreatedEvent(newRequest, TYPE, RequestStatus.CREATED.name());
        outboxService.create(event, ServiceName.SAGA);

        return event;
    }

    @Override
    public EducationRequestCreatedEvent getEducationRequest(Long id) {
        log.debug("Fetching education request with ID: {}", id);

        EducationRequest request =
                repository.findById(id).orElseThrow(() -> new NotFoundException("Request not found for ID: " + id));

        return educationMapper.toEducationRequestCreatedEvent(
                request, TYPE, request.getStatus().name());
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Object payload) {
        EducationRequest request = getRequest(id);

        switch (payload) {
            case StatusUpdateDto dto
            when dto.status() == RequestStatus.SUCCESS -> {
                changeStatus(request, RequestStatus.SUCCESS);

                outboxService.create(
                        educationMapper.toEducationRequestSuccessfulEvent(request, TYPE, isPresentTime(request)),
                        ServiceName.SAGA);
            }
            case StatusUpdateDto dto -> changeStatus(request, dto.status());

            case EducationApproveRequestCommand c -> changeStatus(request, RequestStatus.APPROVED);

            case EducationRejectRequestCommand c -> changeStatus(request, RequestStatus.REJECTED);

            case EducationFinishRequestCommand c -> changeStatus(request, RequestStatus.FINISHED);

            default -> throw new IllegalArgumentException("Unknown payload type: " + payload);
        }
    }

    private EducationRequest getRequest(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Request not found for ID: " + id));
    }

    private void changeStatus(EducationRequest request, RequestStatus status) {
        request.setStatus(status);
        repository.save(request);
        log.debug("Request status for ID {} was successfully updated to {}", request.getId(), status);
    }

    private boolean isPresentTime(EducationRequest request) {
        return request.getPeriodFrom().getDayOfYear() == LocalDate.now().getDayOfYear();
    }
}
