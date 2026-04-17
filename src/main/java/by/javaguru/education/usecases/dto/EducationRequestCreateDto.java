package by.javaguru.education.usecases.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EducationRequestCreateDto(
        @NotNull(message = "Employee's name must not be null") String name,

        @NotNull(message = "Employee's surname must not be null") String surname,

        @NotNull(message = "PeriodFrom must not be null") YearMonth periodFrom,
        @NotNull(message = "periodTo must not be null") YearMonth periodTo,

        @NotNull(message = "Employee's cvUuid must not be null") UUID cvUuid,

        @NotNull(message = "Budget must not be null") BigDecimal budget,
        @NotNull(message = "School name must not be null") String school,
        @NotNull(message = "Course name must not be null") String courseName,
        String description,
        String certificateUrl) {}
