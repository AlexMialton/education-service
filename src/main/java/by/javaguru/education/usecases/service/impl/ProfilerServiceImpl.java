package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.usecases.client.ProfilerClient;
import by.javaguru.education.usecases.dto.UpdateCvDto;
import by.javaguru.education.usecases.service.ProfilerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfilerServiceImpl implements ProfilerService {

    private final ProfilerClient profilerClient;

    @Override
    public void updateCv(UpdateCvDto dto) {
        profilerClient.updateCv(dto);
    }
}
