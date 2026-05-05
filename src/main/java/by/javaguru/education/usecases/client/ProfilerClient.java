package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.AddEducationInfoDto;
import java.util.UUID;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

public interface ProfilerClient {

    @PatchMapping("/api/v1/cvs/{cvUuid}/education")
    AddEducationInfoDto updateCv(@PathVariable("cvUuid") UUID cvUuid, AddEducationInfoDto dto);
}
