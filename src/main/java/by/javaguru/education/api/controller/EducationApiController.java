package by.javaguru.education.api.controller;

import by.javaguru.education.api.dto.CvUpdateDto;
import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.StatusUpdateDto;
import by.javaguru.education.usecases.service.EducationService;
import by.javaguru.jdmik17.common.education.EducationCreateRequestEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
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

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Request successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @Operation(summary = "Save EducationRequest")
    public ResponseEntity<EducationCreateRequestEvent> create(@RequestBody @Valid EducationRequestDto dto) {

        log.debug("Input data for creating education request: {} ", dto);
        var response = educationService.create(dto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Request found")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Get EducationRequest", description = "Get EducationRequest by Id")
    public ResponseEntity<EducationCreateRequestEvent> get(@PathVariable Long requestId) {

        log.debug("Input id of Request: {} ", requestId);
        EducationCreateRequestEvent request = educationService.getEducationRequest(requestId);
        log.debug("Getting request from database: {} ", request);

        return new ResponseEntity<>(request, HttpStatus.OK);
    }

    @PatchMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Status successfully updated")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Update Request Status", description = "Update Request Status by Id")
    public ResponseEntity<EducationCreateRequestEvent> update(
            @PathVariable Long requestId, @RequestBody @Valid StatusUpdateDto dto) {

        log.debug("Updating Request with id {} by the status: {} ", requestId, dto);
        var response = educationService.updateStatus(requestId, dto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/api/v1/cvs/{cvUuid}/education")
    @ApiResponse(responseCode = "200", description = "CV updated")
    @ApiResponse(responseCode = "404", description = "CV not updated")
    @Operation(summary = "Update CV", description = "Update CV by uuid")
    public ResponseEntity<CvUpdateDto> update(@PathVariable UUID cvUuid, @RequestBody @Valid CvUpdateDto dto) {

        log.debug("Updating CV with uuid {} by data: {} ", cvUuid, dto);
        var response = educationService.updateCv(cvUuid, dto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
