package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.resources.ResourcesBadRequestException;
import by.javaguru.education.api.exception.resources.ResourcesNotFoundException;
import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import by.javaguru.education.usecases.service.ResourcesService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourcesServiceImpl implements ResourcesService {

    private final ResourcesClient resourcesClient;

    @Override
    @Retry(name = "resources-service")
    @CircuitBreaker(name = "resources-service", fallbackMethod = "createResourcesFallback")
    public AvailabilityResponseDto checkResources(AvailabilityRequestDto dto) {
        var response = resourcesClient.checkResources(dto);
        log.debug("Employee is available for the course period: {}", response.passed());
        return response;
    }

    @Override
    public AvailabilityResponseDto createResourcesFallback(AvailabilityRequestDto dto, Throwable exception) {
        if (exception instanceof ResourcesNotFoundException || exception instanceof ResourcesBadRequestException) {
            throw (RuntimeException) exception;
        }

        // Otherwise, it's a server error or open circuit, so return availabilityPassed = false
        log.warn("Fallback method called for checkResources {}", dto, exception);
        return AvailabilityResponseDto.builder().passed(false).build();
    }
}
