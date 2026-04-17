package by.javaguru.education.usecases.dto;

import by.javaguru.education.persistence.util.RequestStatus;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EducationRequestResponseDto(
        Long id,
        UUID cvUuid,
        YearMonth periodFrom,
        YearMonth periodTo,
        BigDecimal budget,
        String school,
        String courseName,
        String description,
        String certificateUrl,
        RequestStatus status) {}
