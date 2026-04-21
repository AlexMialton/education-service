package by.javaguru.education.usecases.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record BudgetRequestDto(
        @NotNull(message = "Request Id must not be null") Long requestId,

        @NotNull(message = "Type must not be null") @Schema(defaultValue = "education", description = "Service type")
        String type,

        @NotNull(message = "Budget must not be null") @DecimalMin(value = "0.0", inclusive = false, message = "Budget must be greater than 0") @Schema(defaultValue = "1000.00", description = "Education budget")
        BigDecimal budget) {}
