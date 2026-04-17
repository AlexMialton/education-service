package by.javaguru.education.api.controller;

import by.javaguru.education.usecases.dto.*;
import by.javaguru.education.usecases.service.EducationRequestProcessService;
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
@RequestMapping("/api/v1/request")
@Slf4j
public class EducationRequestApiController {

    private final EducationRequestProcessService requestService;

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Request successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @Operation(summary = "Save EducationRequest")
    public ResponseEntity<EducationRequestResponseDto> create(@RequestBody @Valid EducationRequestCreateDto createDto) {
        log.debug("Input data for creating education request: {} ", createDto);
        EducationRequestResponseDto responseRequest = requestService.create(createDto);

        return new ResponseEntity<>(responseRequest, HttpStatus.CREATED);
    }

    @GetMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Request found")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Get EducationRequest", description = "Get EducationRequest by Id")
    public ResponseEntity<EducationRequestResponseDto> get(@PathVariable Long requestId) {

        log.debug("Input id of Request: {} ", requestId);
        EducationRequestResponseDto request = requestService.getEducationRequest(requestId);
        log.debug("Getting request from database: {} ", request);

        return new ResponseEntity<>(request, HttpStatus.OK);
    }

    @PatchMapping("/{requestId}")
    @ApiResponse(responseCode = "200", description = "Status successfully updated")
    @ApiResponse(responseCode = "404", description = "Request not found")
    @Operation(summary = "Update Request Status", description = "Update Request Status by Id")
    public ResponseEntity<EducationRequestResponseDto> update(
            @PathVariable Long requestId, @RequestBody @Valid EducationRequestStatusUpdateDto updateDto) {

        log.debug("Updating Request with id {} by the status: {} ", requestId, updateDto);
        EducationRequestResponseDto responseDto = requestService.updateStatus(requestId, updateDto.status());

        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
}
