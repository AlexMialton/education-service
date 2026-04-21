package by.javaguru.education.usecases.client.impl;

import by.javaguru.education.api.exeption.ResourcesServiceException;
import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import java.util.Optional;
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
public class ResourcesRestClient implements ResourcesClient {

    @Value("${remote.resources-service.base-url}")
    @Setter // for testing
    private String resourcesServiceBaseUrl;

    private final RestTemplate restTemplate;

    @Override
    public AvailabilityResponseDto checkResources(AvailabilityRequestDto dto) {
        try {
            var response = restTemplate.postForEntity(
                    resourcesServiceBaseUrl + "/api/v1/resources/check", dto, AvailabilityResponseDto.class);
            log.debug("Availability check request was created: {}", response);
            return Optional.ofNullable(response.getBody())
                    .orElseThrow(() -> new ResourcesServiceException("Resources service returned an empty body."));

        } catch (HttpClientErrorException e) {
            log.error(
                    "Client error calling Resources service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ResourcesServiceException("Invalid request: " + e.getResponseBodyAsString());

        } catch (HttpServerErrorException e) {
            log.error("Server error from Resources service: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ResourcesServiceException("Resources service is having internal issues.");

        } catch (RestClientException e) {
            log.warn("Failed to check availability: {}", e.getMessage());
            throw new ResourcesServiceException("Resources service unavailable: " + e.getMessage());
        }
    }
}
