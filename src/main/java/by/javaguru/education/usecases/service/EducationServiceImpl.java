package by.javaguru.education.usecases.service;

import static by.javaguru.jdmik17.common.RequestStatus.CREATED;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.outbox.OutboxService;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.education.EducationEvent;
import by.javaguru.jdmik17.common.saga.StatusChangeCommand;
import io.opentelemetry.api.trace.Span;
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

    private static final String TYPE = ServiceName.EDUCATION_SAGA.name();

    @Override
    @Transactional
    public EducationEvent create(EducationRequestDto dto) {

        EducationRequest newRequest = educationMapper.toEntity(dto);
        newRequest.setStatus(CREATED);

        repository.save(newRequest);
        log.debug("The request with the Id {} was saved", newRequest.getId());

        Span span = Span.current();

        String traceId = span.getSpanContext().getTraceId();
        String spanId = span.getSpanContext().getSpanId();

        var event = educationMapper.toEducationEvent(newRequest, TYPE, isPresentTime(newRequest), CREATED.name());
        outboxService.create(event, ServiceName.EDUCATION_SAGA, traceId, spanId);

        return event;
    }

    @Override
    public EducationEvent getEducationRequest(Long id) {
        log.debug("Fetching education request with ID: {}", id);

        EducationRequest request =
                repository.findById(id).orElseThrow(() -> new NotFoundException("Request not found for ID: " + id));

        return educationMapper.toEducationEvent(
                request, TYPE, isPresentTime(request), request.getStatus().name());
    }

    @Override
    @Transactional
    public void updateStatus(StatusChangeCommand command) {
        EducationRequest request = getRequest(command.requestId());

        changeStatus(request, command.status());

        if (command.status() == RequestStatus.SUCCESS) {
            var educationEvent = educationMapper.toEducationEvent(
                    request, TYPE, isPresentTime(request), command.status().name());

            Span span = Span.current();

            String traceId = span.getSpanContext().getTraceId();
            String spanId = span.getSpanContext().getSpanId();

            outboxService.create(educationEvent, ServiceName.EDUCATION_SAGA, traceId, spanId);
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
