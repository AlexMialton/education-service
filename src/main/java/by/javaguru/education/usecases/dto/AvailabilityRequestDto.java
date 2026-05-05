package by.javaguru.education.usecases.dto;

import by.javaguru.education.usecases.util.Periodic;
import by.javaguru.education.validation.PeriodToAfterOrEqualToPeriodFromValidation;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;

@PeriodToAfterOrEqualToPeriodFromValidation
@Builder
public record AvailabilityRequestDto(
        @NotNull(message = "Id must not be null") @Schema(defaultValue = "1", description = "Education id")
        Long requestId,

        @NotNull(message = "Type must not be null") @Schema(defaultValue = "education", description = "Service type")
        String type,

        @NotBlank(message = "Name must not be blank") @Size(max = 30, message = "Name is too long, max 30 symbols") @Schema(defaultValue = "Ivan", description = "Employee name")
        String name,

        @NotBlank(message = "Surname must not be blank") @Size(max = 30, message = "Surname is too long, max 30 symbols") @Schema(defaultValue = "Ivanov", description = "Employee surname")
        String surname,

        @NotNull(message = "uuid CV must not be null") @Schema(defaultValue = "be64a8c6-b308-4458-9a84-0035e3ca07e8", description = "uuid CV из Profiler service")
        UUID cvUuid,

        @NotNull(message = "PeriodFrom must not be null") @FutureOrPresent(message = "PeriodFrom cannot be in the past") @Schema(defaultValue = "2026-05-01", description = "Education start")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate periodFrom,

        @NotNull(message = "PeriodTo must not be null") @FutureOrPresent(message = "PeriodTo cannot be in the past") @Schema(defaultValue = "2026-05-01", description = "Education end")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate periodTo)
        implements Periodic<LocalDate> {}
