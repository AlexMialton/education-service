package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import by.javaguru.education.usecases.service.ResourcesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourcesServiceImpl implements ResourcesService {

    private final ResourcesClient resourcesClient;

    @Override
    public AvailabilityResponseDto checkResources(AvailabilityRequestDto dto) {
        var response = resourcesClient.checkResources(dto);
        log.debug("Employee is available for the course period: {}", response.passed());
        return response;
    }
}
