package by.javaguru.education.unit;

import static org.mockito.Mockito.*;

import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import by.javaguru.education.usecases.service.impl.ResourcesServiceImpl;
import by.javaguru.education.util.ResourcesTestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ResourceServiceTest {

    @Mock
    private ResourcesClient resourcesClient;

    @InjectMocks
    private ResourcesServiceImpl resourcesService;

    @Test
    void callResources() {
        AvailabilityRequestDto createDto = ResourcesTestData.getResourcesCreateDto();
        AvailabilityResponseDto responseDto = ResourcesTestData.getResourcesResponseDto();

        when(resourcesClient.checkResources(createDto)).thenReturn(responseDto);

        resourcesService.checkResources(createDto);
        verify(resourcesClient, times(1)).checkResources(createDto);
    }
}
