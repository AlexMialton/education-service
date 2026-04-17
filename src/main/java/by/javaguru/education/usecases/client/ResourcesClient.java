package by.javaguru.education.usecases.client;

import by.javaguru.education.usecases.dto.ResourcesCreateDto;
import by.javaguru.education.usecases.dto.ResourcesResponseDto;

public interface ResourcesClient {

    ResourcesResponseDto checkResources(ResourcesCreateDto dto);
}
