package by.javaguru.education.usecases.client.impl;

import by.javaguru.education.usecases.client.ProfilerClient;
import by.javaguru.education.usecases.dto.UpdateCvDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProfilerClientImpl implements ProfilerClient {
    // ToDo: implement the real client
    @Override
    public void updateCv(UpdateCvDto dto) {
        log.debug("Cv was updated");
    }
}
