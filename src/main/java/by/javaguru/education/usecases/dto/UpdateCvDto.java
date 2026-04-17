package by.javaguru.education.usecases.dto;

import java.util.List;
import lombok.Builder;

@Builder
public record UpdateCvDto(List<Object> mainEducations, List<CourseDto> courses) {}
