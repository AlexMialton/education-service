package by.javaguru.education.usecases.service;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.jdmik17.common.education.EducationRequestCreatedEvent;

public interface EducationService {

    EducationRequestCreatedEvent create(EducationRequestDto dto);

    EducationRequestCreatedEvent getEducationRequest(Long id);

    void updateStatus(Long id, Object payload);
}
