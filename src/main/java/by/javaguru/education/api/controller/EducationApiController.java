package by.javaguru.education.api.controller;

import by.javaguru.education.usecases.dto.*;
import by.javaguru.education.usecases.service.EducationProcessService;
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

    private final EducationProcessService requestService;

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Request successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @Operation(summary = "Save EducationRequest")
    public ResponseEntity<EducationResponseDto> create(@RequestBody @Valid EducationRequestDto createDto) {
        log.debug("Input data for creating education request: {} ", createDto);
        EducationResponseDto responseRequest = requestService.create(createDto);

        return new ResponseEntity<>(responseRequest, HttpStatus.CREATED);
    }

    @GetMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Request found")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Get EducationRequest", description = "Get EducationRequest by Id")
    public ResponseEntity<EducationResponseDto> get(@PathVariable Long requestId) {

        log.debug("Input id of Request: {} ", requestId);
        EducationResponseDto request = requestService.getEducationRequest(requestId);
        log.debug("Getting request from database: {} ", request);

        return new ResponseEntity<>(request, HttpStatus.OK);
    }

    @PatchMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Status successfully updated")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Update Request Status", description = "Update Request Status by Id")
    public ResponseEntity<EducationResponseDto> update(
            @PathVariable Long requestId, @RequestBody @Valid EducationStatusUpdateDto updateDto) {

        log.debug("Updating Request with id {} by the status: {} ", requestId, updateDto);
        EducationResponseDto responseDto = requestService.updateStatus(requestId, updateDto.status());

        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
}
