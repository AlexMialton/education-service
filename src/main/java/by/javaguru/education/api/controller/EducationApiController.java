package by.javaguru.education.api.controller;

import static by.javaguru.jdmik17.common.ServiceName.EDUCATION;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.UpdateStatusDto;
import by.javaguru.education.usecases.mapper.EducationMapper;
import by.javaguru.education.usecases.service.EducationService;
import by.javaguru.jdmik17.common.education.EducationEvent;
import by.javaguru.jdmik17.common.saga.StatusChangeCommand;
import io.micrometer.tracing.Tracer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "EducationRequestService Controller", description = "API for working with education requests")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/education/request")
@Slf4j
public class EducationApiController {

    private final EducationService educationService;
    private final EducationMapper mapper;

    private final Tracer tracer;

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Request successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @Operation(summary = "Save EducationRequest")
    public ResponseEntity<EducationEvent> create(@RequestBody @Valid EducationRequestDto dto) {

        log.debug("Input data for creating education request: {} ", dto);

        var currentSpan = this.tracer.currentSpan();
        if (currentSpan == null) {
            currentSpan = this.tracer.nextSpan().start();
        }
        String traceId = currentSpan.context().traceId();

        var response = educationService.create(dto, traceId);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Request found")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Get EducationRequest", description = "Get EducationRequest by Id")
    public ResponseEntity<EducationEvent> get(@PathVariable Long requestId) {

        log.debug("Input id of Request: {} ", requestId);
        EducationEvent request = educationService.getEducationRequest(requestId);
        log.debug("Getting request from database: {} ", request);

        return new ResponseEntity<>(request, HttpStatus.OK);
    }

    @PatchMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Status successfully updated")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Update Request Status", description = "Update Request Status by Id")
    public ResponseEntity<StatusChangeCommand> updateStatus(
            @PathVariable Long requestId, @RequestBody @Valid UpdateStatusDto dto) {

        log.debug("Updating Request with id {} by the status: {} ", requestId, dto);

        var currentSpan = this.tracer.currentSpan();
        if (currentSpan == null) {
            currentSpan = this.tracer.nextSpan().start();
        }
        String traceId = currentSpan.context().traceId();

        var command = mapper.toStatusChangeCommand(dto, EDUCATION.name(), requestId);
        educationService.updateStatus(command, traceId);

        return new ResponseEntity<>(command, HttpStatus.OK);
    }
}
