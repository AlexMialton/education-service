package by.javaguru.education.usecases.service;

import by.javaguru.education.usecases.dto.ResourcesCreateDto;
import by.javaguru.education.usecases.dto.ResourcesResponseDto;

public interface ResourcesService {

    ResourcesResponseDto checkResources(ResourcesCreateDto dto);
}
