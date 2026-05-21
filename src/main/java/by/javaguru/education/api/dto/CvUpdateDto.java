package by.javaguru.education.api.dto;

import java.util.List;
import lombok.Builder;

@Builder
public record CvUpdateDto(List<Object> mainEducations, List<CourseDto> courses) {}
