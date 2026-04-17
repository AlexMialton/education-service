package by.javaguru.education.usecases.dto;

import lombok.Builder;

@Builder
public record ResourcesResponseDto(Long id, Long requestId, boolean passed) {}
