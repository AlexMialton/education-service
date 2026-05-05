package by.javaguru.education.usecases.service;

import by.javaguru.education.usecases.dto.AddEducationInfoDto;
import java.util.UUID;

public interface ProfilerService {

    AddEducationInfoDto updateCv(UUID cvUuid, AddEducationInfoDto dto);

    void createProfilerFallback(AddEducationInfoDto dto, Throwable exception);
}
