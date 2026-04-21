package by.javaguru.education.usecases.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record CourseDto(
        Integer sequenceNumber,

        @NotNull(message = "PeriodFrom must not be null") @FutureOrPresent(message = "PeriodTo cannot be in the past") @Schema(defaultValue = "2026-05-01")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate periodFrom,

        @NotNull(message = "PeriodTo must not be null") @FutureOrPresent(message = "PeriodFrom cannot be in the past") @Schema(defaultValue = "2026-05-02")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate periodTo,

        @NotNull(message = "presentTime must not be null") @Schema(defaultValue = "true", description = "Is employee attending requested education programm right now?")
        Boolean presentTime,

        @NotNull(message = "School must not be null") @Schema(defaultValue = "IT School", description = "School name")
        String school,

        @NotNull(message = "Course must not be null") @Schema(defaultValue = "Java Course", description = "Course name")
        String courseName,

        @Schema(
                defaultValue =
                        "On this course one is going to learn how to build an web app using microservice architecture",
                description = "Course description")
        String description,

        String certificateUrl) {}
