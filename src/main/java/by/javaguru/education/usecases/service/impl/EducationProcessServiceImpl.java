package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.util.RequestStatus;
import by.javaguru.education.usecases.dto.*;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationProcessServiceImpl implements EducationProcessService {

    private final EducationPersistenceService requestService;
    private final AccountingService accountingService;
    private final ResourcesService resourcesService;
    private final ProfilerService profilerService;

    private final EducationMapper requestMapper;

    private static final String TYPE = "education";

    @Override
    public EducationResponseDto create(EducationRequestDto dto) {
        // DTO to Entity
        EducationRequest newRequest = requestMapper.toEntity(dto);
        newRequest.setStatus(RequestStatus.CREATED);

        requestService.create(newRequest);
        log.debug("The request with the Id {} was saved", newRequest.getId());

        // Trigger external workflows - budget allocation and availability check
        processExternalServices(newRequest);

        return getEducationRequest(newRequest.getId());
    }

    private void processExternalServices(EducationRequest request) {
        log.info("Starting external workflows for request ID: {}", request.getId());

        // Budget-Allocation
        boolean budgetSuccess = tryAllocateBudget(request);
        if (!budgetSuccess) {
            updateStatus(request.getId(), RequestStatus.BUDGET_FAILED);
            log.warn("Budget allocation failed for request ID: {}", request.getId());
            return;
        }

        // Resources-Check
        boolean resourcesPassed = tryCheckResources(request);
        if (!resourcesPassed) {
            updateStatus(request.getId(), RequestStatus.RESOURCES_FAILED);
            log.warn("Resource check failed for employee in request ID: {}", request.getId());
            return;
        }

        // Update status
        updateStatus(request.getId(), RequestStatus.APPROVED);
        log.info("Request ID: {} successfully approved", request.getId());
    }

    private boolean tryAllocateBudget(EducationRequest request) {
        BudgetResponseDto response =
                accountingService.allocateBudget(new BudgetRequestDto(request.getId(), TYPE, request.getBudget()));
        return response != null && response.allocated();
    }

    private boolean tryCheckResources(EducationRequest request) {
        AvailabilityResponseDto response = resourcesService.checkResources(new AvailabilityRequestDto(
                request.getId(),
                TYPE,
                request.getName(),
                request.getSurname(),
                request.getCvUuid(),
                request.getPeriodFrom(),
                request.getPeriodTo()));
        return response != null && response.passed();
    }

    @Override
    public EducationResponseDto getEducationRequest(Long id) {
        log.debug("Fetching education request with ID: {}", id);

        return requestMapper.toDto(requestService.getEducationRequest(id));
    }

    @Override
    public EducationResponseDto updateStatus(Long id, RequestStatus newStatus) {
        var request = requestService.getEducationRequest(id);
        request.setStatus(newStatus);

        if (newStatus == RequestStatus.SUCCESS) {
            updateCv(
                    request.getCvUuid(),
                    AddEducationInfoDto.builder()
                            .mainEducations(new ArrayList<>())
                            .courses(List.of(CourseRequestDto.builder()
                                    .sequenceNumber(1)
                                    .periodFrom(request.getPeriodFrom())
                                    .periodTo(request.getPeriodTo())
                                    .presentTime(!request.getPeriodTo().isBefore(LocalDate.now()))
                                    .school(request.getSchool())
                                    .courseName(request.getCourseName())
                                    .description(request.getDescription())
                                    .certificateUrl(request.getCertificateUrl())
                                    .build()))
                            .build(),
                    id);

            request.setStatus(RequestStatus.FINISHED);
        }
        requestService.create(request);
        return requestMapper.toDto(request);
    }

    private void updateCv(UUID cvUuid, AddEducationInfoDto dto, Long id) {
        try {
            profilerService.updateCv(cvUuid, dto);
            log.info("CV successfully updated for request {}", id);
        } catch (Exception e) {
            log.error("Failed to update CV for request {}", id, e);
            throw new RuntimeException("CV Update failed, status not finalized", e);
        }
    }
}
