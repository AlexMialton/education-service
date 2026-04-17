package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.persistence.model.EducationRequest;
import by.javaguru.education.persistence.util.RequestStatus;
import by.javaguru.education.usecases.dto.*;
import by.javaguru.education.usecases.mapper.EducationRequestMapper;
import by.javaguru.education.usecases.service.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationRequestProcessServiceImpl implements EducationRequestProcessService {

    private final EducationRequestPersistenceService requestService;
    private final AccountingService accountingService;
    private final ResourcesService resourcesService;
    private final ProfilerService profilerService;

    private final EducationRequestMapper requestMapper;

    private static final String TYPE = "education";

    @Override
    public EducationRequestResponseDto create(EducationRequestCreateDto dto) {
        // DTO to Entity
        EducationRequest newRequest = requestMapper.toEntity(dto);
        newRequest.setStatus(RequestStatus.CREATED);

        requestService.create(newRequest);
        log.debug("The request with the Id {} was saved", newRequest.getId());

        // Trigger external workflows - budget allocation and availability check
        processExternalServices(newRequest);

        return requestMapper.toDto(newRequest);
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

        log.info("Starting external workflows for request ID: {}", request.getId());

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
        try {
            BudgetAllocationResponseDto response = accountingService.allocateBudget(
                    new BudgetAllocationCreateDto(request.getId(), TYPE, request.getBudget()));
            return response != null && response.allocated();
        } catch (Exception e) {
            log.error("Technical error during budget allocation for ID: {}", request.getId(), e);
            return false;
        }
    }

    private boolean tryCheckResources(EducationRequest request) {
        try {
            ResourcesResponseDto response = resourcesService.checkResources(new ResourcesCreateDto(
                    request.getId(),
                    TYPE,
                    request.getName(),
                    request.getSurname(),
                    request.getCvUuid(),
                    request.getPeriodFrom(),
                    request.getPeriodTo()));
            return response != null && response.passed();
        } catch (Exception e) {
            log.error("Technical error during resource check for ID: {}", request.getId(), e);
            return false;
        }
    }

    @Override
    public EducationRequestResponseDto getEducationRequest(Long id) {
        log.debug("Fetching education request with ID: {}", id);

        return requestMapper.toDto(requestService.getEducationRequest(id));
    }

    @Override
    public EducationRequestResponseDto updateStatus(Long id, RequestStatus newStatus) {
        var request = requestService.getEducationRequest(id);
        request.setStatus(newStatus);

        if (newStatus == RequestStatus.SUCCESS) {
            updateCv(
                    UpdateCvDto.builder()
                            .mainEducations(new ArrayList<>())
                            .courses(List.of(CourseDto.builder()
                                    .sequenceNumber(1)
                                    .periodFrom(request.getPeriodFrom())
                                    .periodTo(request.getPeriodTo())
                                    .presentTime(request.getPeriodTo().compareTo(YearMonth.now()) >= 0)
                                    .school(request.getSchool())
                                    .courseName(request.getCourseName())
                                    .description(request.getDescription())
                                    .certificateUrl(request.getCertificateUrl())
                                    .build()))
                            .build(),
                    id);

            request.setStatus(RequestStatus.FINISHED);
        }
        return requestMapper.toDto(request);
    }

    private void updateCv(UpdateCvDto dto, Long id) {
        try {
            profilerService.updateCv(dto);
            log.info("CV successfully updated for request {}", id);
        } catch (Exception e) {
            log.error("Failed to update CV for request {}", id, e);
            throw new RuntimeException("CV Update failed, status not finalized", e);
        }
    }
}
