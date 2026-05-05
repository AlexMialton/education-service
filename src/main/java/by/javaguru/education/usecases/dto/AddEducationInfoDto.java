package by.javaguru.education.usecases.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;

@Builder
public record AddEducationInfoDto(
        @Valid @NotNull List<Object> mainEducations,
        @Valid @NotNull List<CourseRequestDto> courses) {}
