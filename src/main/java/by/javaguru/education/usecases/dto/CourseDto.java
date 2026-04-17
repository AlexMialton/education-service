package by.javaguru.education.usecases.dto;

import java.time.YearMonth;
import lombok.Builder;

@Builder
public record CourseDto(
        Integer sequenceNumber,
        YearMonth periodFrom,
        YearMonth periodTo,
        Boolean presentTime,
        String school,
        String courseName,
        String description,
        String certificateUrl) {}
