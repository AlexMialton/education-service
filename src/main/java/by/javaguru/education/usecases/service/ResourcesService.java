package by.javaguru.education.usecases.service;

import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;

public interface ResourcesService {

    AvailabilityResponseDto checkResources(AvailabilityRequestDto dto);

    AvailabilityResponseDto createResourcesFallback(AvailabilityRequestDto dto, Throwable exception);
}
