package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import org.springframework.web.bind.annotation.PostMapping;

public interface ResourcesClient {

    @PostMapping("/api/v1/resources/check")
    AvailabilityResponseDto checkResources(AvailabilityRequestDto dto);
}
