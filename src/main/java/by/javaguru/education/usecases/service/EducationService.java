package by.javaguru.education.usecases.service;

import by.javaguru.education.api.dto.CvUpdateDto;
import by.javaguru.education.api.dto.EducationRequestDto;
import by.javaguru.education.api.dto.StatusUpdateDto;
import by.javaguru.jdmik17.common.education.EducationCreateRequestEvent;
import java.util.UUID;

public interface EducationService {

    EducationCreateRequestEvent create(EducationRequestDto dto);

    EducationCreateRequestEvent updateStatus(Long id, StatusUpdateDto dto);

    EducationCreateRequestEvent getEducationRequest(Long id);

    CvUpdateDto updateCv(UUID cvUuid, CvUpdateDto dto);
}
