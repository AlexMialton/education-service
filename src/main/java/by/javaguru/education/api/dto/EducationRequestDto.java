package by.javaguru.education.api.dto;

import by.javaguru.education.validation.DateUpperLimitFromCurrentYearValidation;
import by.javaguru.education.validation.PeriodToAfterOrEqualToPeriodFromValidation;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;

@Builder
@PeriodToAfterOrEqualToPeriodFromValidation
public record EducationRequestDto(
        @NotBlank(message = "Name must not be blank") @Size(max = 30, message = "Name is too long, max 30 symbols") @Schema(defaultValue = "Ivan", description = "Employee name")
        String name,

        @NotBlank(message = "Surname must not be blank") @Size(max = 30, message = "Surname is too long, max 30 symbols") @Schema(defaultValue = "Ivanov", description = "Employee surname")
        String surname,

        @NotNull(message = "PeriodFrom must not be null") @FutureOrPresent(message = "PeriodFrom cannot be in the past") @Schema(defaultValue = "2026-10-01", description = "Education start")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate periodFrom,

        @DateUpperLimitFromCurrentYearValidation(value = 2L)
        @NotNull(message = "PeriodTo must not be null") @FutureOrPresent(message = "PeriodTo cannot be in the past") @Schema(defaultValue = "2026-10-02", description = "Education end")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate periodTo,

        @NotNull(message = "uuid CV must not be null") @Schema(defaultValue = "be64a8c6-b308-4458-9a84-0035e3ca07e8", description = "uuid CV из Profiler service")
        UUID cvUuid,

        @NotNull(message = "Budget must not be null") @DecimalMin(value = "0.0", inclusive = false, message = "Budget must be greater than 0") @Schema(defaultValue = "1000.00", description = "Education budget")
        BigDecimal budget,

        @NotNull(message = "School must not be null") @Schema(defaultValue = "IT School", description = "School name")
        String school,

        @NotNull(message = "Course must not be null") @Schema(defaultValue = "Java Course", description = "Course name")
        String courseName,

        @Schema(
                defaultValue = "Employee needs to learn Kafka, so he can be moved to another department",
                description = "Education description")
        String description,

        String certificateUrl) {}
