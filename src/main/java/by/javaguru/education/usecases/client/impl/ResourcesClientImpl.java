package by.javaguru.education.usecases.client.impl;

import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.ResourcesCreateDto;
import by.javaguru.education.usecases.dto.ResourcesResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ResourcesClientImpl implements ResourcesClient {
    // ToDo: implement the real client
    @Override
    public ResourcesResponseDto checkResources(ResourcesCreateDto dto) {
        return new ResourcesResponseDto(1L, 1L, true);
    }
}
