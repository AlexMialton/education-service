package by.javaguru.education.usecases.dto;

import by.javaguru.education.persistence.util.RequestStatus;
import lombok.Builder;

@Builder
public record EducationRequestStatusUpdateDto(RequestStatus status) {}
