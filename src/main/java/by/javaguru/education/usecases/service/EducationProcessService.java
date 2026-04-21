package by.javaguru.education.usecases.service;

import by.javaguru.education.persistence.util.RequestStatus;
import by.javaguru.education.usecases.dto.EducationRequestDto;
import by.javaguru.education.usecases.dto.EducationResponseDto;

public interface EducationProcessService {

    EducationResponseDto create(EducationRequestDto dto);

    EducationResponseDto updateStatus(Long id, RequestStatus newStatus);

    EducationResponseDto getEducationRequest(Long id);
}
