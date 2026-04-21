package by.javaguru.education.usecases.client.impl;

import by.javaguru.education.api.exeption.ProfilerServiceException;
import by.javaguru.education.usecases.client.ProfilerClient;
import by.javaguru.education.usecases.dto.UpdateCvDto;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProfilerRestClient implements ProfilerClient {

    @Value("${remote.profiler-service.base-url}")
    @Setter // for testing
    private String profilerBaseUrl;

    private final RestTemplate restTemplate;

    @Override
    public void updateCv(UpdateCvDto dto) {
        try {
            restTemplate.postForEntity(profilerBaseUrl + "/api/v1/cvs/{cvUuid}/education", dto, Boolean.class);
            log.debug("Requested CV-update");

        } catch (HttpClientErrorException e) {
            log.error("Client error calling Profiler service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ProfilerServiceException("Invalid request: " + e.getResponseBodyAsString());

        } catch (HttpServerErrorException e) {
            log.error("Server error from Profiler service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ProfilerServiceException("Profiler service is having internal issues.");

        } catch (RestClientException e) {
            log.warn("Failed to request CV-update: {}", e.getMessage());
            throw new ProfilerServiceException("Profiler-service service unavailable: " + e.getMessage());
        }
    }
}
