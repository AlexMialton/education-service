package by.javaguru.education.usecases.service;

import by.javaguru.education.usecases.dto.UpdateCvDto;

public interface ProfilerService {

    void updateCv(UpdateCvDto dto);

    void createProfilerFallback(UpdateCvDto dto, Throwable exception);
}
