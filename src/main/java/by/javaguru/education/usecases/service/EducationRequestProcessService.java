package by.javaguru.education.usecases.service;

import by.javaguru.education.persistence.util.RequestStatus;
import by.javaguru.education.usecases.dto.EducationRequestCreateDto;
import by.javaguru.education.usecases.dto.EducationRequestResponseDto;

public interface EducationRequestProcessService {

    EducationRequestResponseDto create(EducationRequestCreateDto dto);

    EducationRequestResponseDto updateStatus(Long id, RequestStatus newStatus);

    EducationRequestResponseDto getEducationRequest(Long id);
}
