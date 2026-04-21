package by.javaguru.education.usecases.dto;

import by.javaguru.education.persistence.util.RequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EducationResponseDto(
        @Schema(defaultValue = "1", description = "Education id")
        Long id,

        @Schema(defaultValue = "Ivan", description = "Employee name")
        String name,

        @Schema(defaultValue = "Ivanov", description = "Employees surname")
        String surname,

        @Schema(defaultValue = "2026-05-01", description = "Education start")
        LocalDate periodFrom,

        @Schema(defaultValue = "2026-05-02", description = "Education end")
        LocalDate periodTo,

        @Schema(defaultValue = "be64a8c6-b308-4458-9a84-0035e3ca07e8", description = "uuid CV из Profiler service")
        UUID cvUuid,

        @Schema(defaultValue = "1000.00", description = "Education budget")
        BigDecimal budget,

        @Schema(defaultValue = "IT School", description = "School name")
        String school,

        @Schema(defaultValue = "Java Course", description = "Course name")
        String courseName,

        @Schema(
                defaultValue = "Employee needs to learn Kafka, so he can be moved to another department",
                description = "Education description")
        String description,

        String certificateUrl,

        @Schema(defaultValue = "CREATED", description = "Vacation status")
        RequestStatus status) {}
