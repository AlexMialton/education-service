package by.javaguru.education.usecases.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record AvailabilityResponseDto(
        @Schema(defaultValue = "1", description = "Budget allocation request id")
        Long id,

        @Schema(defaultValue = "2", description = "Education request id")
        Long requestId,

        @Schema(defaultValue = "true", description = "Availability check success flag")
        boolean passed) {}
