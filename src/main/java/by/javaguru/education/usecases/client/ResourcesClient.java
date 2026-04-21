package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;

public interface ResourcesClient {

    AvailabilityResponseDto checkResources(AvailabilityRequestDto dto);
}
