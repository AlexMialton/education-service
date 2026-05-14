package by.javaguru.education.usecases.service;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.StatusUpdateDto;
import by.javaguru.jdmik17.common.education.EducationCreateRequestEvent;

public interface EducationService {

    EducationCreateRequestEvent create(EducationRequestDto dto);

    EducationCreateRequestEvent updateStatus(Long id, StatusUpdateDto dto);

    EducationCreateRequestEvent getEducationRequest(Long id);
}
