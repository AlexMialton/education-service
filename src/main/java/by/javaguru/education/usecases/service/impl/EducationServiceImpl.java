package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.StatusUpdateDto;
import by.javaguru.education.api.exception.NotFoundException;
import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.repository.EducationRepository;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.*;
import by.javaguru.jdmik17.common.RequestStatus;
import by.javaguru.jdmik17.common.ServiceName;
import by.javaguru.jdmik17.common.education.EducationCreateRequestEvent;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationServiceImpl implements EducationService {

    private final AccountingService accountingService;
    private final EducationRepository repository;
    private final EducationMapper requestMapper;

    private static final String TYPE = ServiceName.EDUCATION.toString().toLowerCase(Locale.ROOT);

    @Override
    @Transactional // Since we have 2 tx Managers in our project - JPA one and kafka one, we need to specify which one
    // for the annotation to use.
    // We can do it by adding (transactionalManager="transactionalManager (Bean name)") to the annotation
    // or making the JpaTransactionManager @Primary in the configuration class
    public EducationCreateRequestEvent create(EducationRequestDto dto) {

        EducationRequest newRequest = requestMapper.toEntity(dto);
        newRequest.setStatus(RequestStatus.CREATED);

        repository.save(newRequest);
        log.debug("The request with the Id {} was saved", newRequest.getId());

        accountingService.allocateBudget(requestMapper.toAccountingCommand(newRequest, TYPE));

        return requestMapper.toEvent(newRequest);
    }

    @Override
    public EducationCreateRequestEvent getEducationRequest(Long id) {
        log.debug("Fetching education request with ID: {}", id);

        EducationRequest request =
                repository.findById(id).orElseThrow(() -> new NotFoundException("Request not found for ID: " + id));

        return requestMapper.toEvent(request);
    }

    @Override
    @Transactional
    public EducationCreateRequestEvent updateStatus(Long id, StatusUpdateDto dto) {

        EducationRequest request =
                repository.findById(id).orElseThrow(() -> new NotFoundException("Request not found for ID: " + id));

        request.setStatus(dto.status());
        repository.save(request);
        log.debug("Request status was successfully updated to {}", dto.status());

        return requestMapper.toEvent(request);
    }
}
