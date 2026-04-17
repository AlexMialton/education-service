package by.javaguru.education.usecases.dto;

import jakarta.validation.constraints.NotNull;
import java.time.YearMonth;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ResourcesCreateDto(
        Long requestId,
        String type,
        String name,
        String surname,

        @NotNull(message = "Employee's cvUuid must not be null") UUID cvUuid,

        YearMonth periodFrom,
        YearMonth periodTo) {}
