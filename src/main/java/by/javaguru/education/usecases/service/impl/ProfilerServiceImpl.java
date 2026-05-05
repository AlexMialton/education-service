package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.api.exception.resources.ResourcesBadRequestException;
import by.javaguru.education.api.exception.resources.ResourcesNotFoundException;
import by.javaguru.education.usecases.client.ProfilerClient;
import by.javaguru.education.usecases.dto.AddEducationInfoDto;
import by.javaguru.education.usecases.service.ProfilerService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfilerServiceImpl implements ProfilerService {

    private final ProfilerClient profilerClient;

    @Override
    @Retry(name = "profiler-service")
    @CircuitBreaker(name = "profiler-service", fallbackMethod = "createProfilerFallback")
    public AddEducationInfoDto updateCv(UUID cvUuid, AddEducationInfoDto dto) {
        var result = profilerClient.updateCv(cvUuid, dto);
        log.debug("CV-update went successfully");
        return result;
    }

    @Override
    public void createProfilerFallback(AddEducationInfoDto dto, Throwable exception) {
        if (exception instanceof ResourcesNotFoundException || exception instanceof ResourcesBadRequestException) {
            throw (RuntimeException) exception;
        }

        // Otherwise, it's a server error or open circuit, so return availabilityPassed = false
        log.warn("Fallback method called for updateCv {}", dto, exception);
    }
}
