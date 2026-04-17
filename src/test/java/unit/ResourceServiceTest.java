package unit;

import static org.mockito.Mockito.*;

import by.javaguru.education.usecases.client.ResourcesClient;
import by.javaguru.education.usecases.dto.ResourcesCreateDto;
import by.javaguru.education.usecases.dto.ResourcesResponseDto;
import by.javaguru.education.usecases.service.impl.ResourcesServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import util.ResourcesTestData;

@ExtendWith(MockitoExtension.class)
public class ResourceServiceTest {

    @Mock
    private ResourcesClient resourcesClient;

    @InjectMocks
    private ResourcesServiceImpl resourcesService;

    @Test
    void callResources() {
        ResourcesCreateDto createDto = ResourcesTestData.getResourcesCreateDto();
        ResourcesResponseDto responseDto = ResourcesTestData.getResourcesResponseDto();

        when(resourcesClient.checkResources(createDto)).thenReturn(responseDto);

        resourcesService.checkResources(createDto);
        verify(resourcesClient, times(1)).checkResources(createDto);
    }
}
