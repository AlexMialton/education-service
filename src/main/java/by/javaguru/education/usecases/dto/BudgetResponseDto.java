package by.javaguru.education.usecases.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record BudgetResponseDto(
        @Schema(defaultValue = "1", description = "Budget allocation request id")
        Long id,

        @Schema(defaultValue = "2", description = "Education id")
        Long requestId,

        @Schema(defaultValue = "true", description = "Budget allocation success flag")
        Boolean allocated) {}
