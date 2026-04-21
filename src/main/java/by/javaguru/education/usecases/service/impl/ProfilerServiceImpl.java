package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.usecases.client.ProfilerClient;
import by.javaguru.education.usecases.dto.UpdateCvDto;
import by.javaguru.education.usecases.service.ProfilerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfilerServiceImpl implements ProfilerService {

    private final ProfilerClient profilerClient;

    @Override
    public void updateCv(UpdateCvDto dto) {
        try {
            profilerClient.updateCv(dto);
            log.debug("CV-update went successfully");
        } catch (Exception e) {
            log.warn("CV-update failed: {}", e.getMessage());
        }
    }
}
