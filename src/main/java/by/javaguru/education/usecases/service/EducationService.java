package by.javaguru.education.usecases.service;

import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.jdmik17.common.education.EducationEvent;
import by.javaguru.jdmik17.common.saga.StatusChangeCommand;

public interface EducationService {

    EducationEvent create(EducationRequestDto dto, String traceId);

    EducationEvent getEducationRequest(Long id);

    void updateStatus(StatusChangeCommand command, String traceId);
}
