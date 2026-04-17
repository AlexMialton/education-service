package by.javaguru.education.usecases.service.impl;

import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.ResourcesCreateDto;
import by.javaguru.education.usecases.dto.ResourcesResponseDto;
import by.javaguru.education.usecases.service.ResourcesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResourcesServiceImpl implements ResourcesService {

    private final ResourcesClient resourcesClient;

    @Override
    public ResourcesResponseDto checkResources(ResourcesCreateDto dto) {
        return resourcesClient.checkResources(dto);
    }
}
