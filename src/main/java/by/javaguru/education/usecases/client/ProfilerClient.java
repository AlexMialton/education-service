package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.UpdateCvDto;
import org.springframework.web.bind.annotation.PostMapping;

public interface ProfilerClient {

    @PostMapping("api/v1/cvs/{cvUuid}/education")
    void updateCv(UpdateCvDto dto);
}
