package util;

import by.javaguru.education.usecases.dto.ResourcesCreateDto;
import by.javaguru.education.usecases.dto.ResourcesResponseDto;
import java.time.YearMonth;
import java.util.UUID;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ResourcesTestData {

    private static final Long REQUEST_ID = 1L;
    private static final String TYPE = "education";
    private static final String NAME = "Ivan";
    private static final String SURNAME = "Ivanov";
    private static final UUID CV_UUID = UUID.fromString("d82e19a3-5c4b-4b1a-8f7d-2b9c0a1d3e4f");
    private static final YearMonth PERIOD_FROM = YearMonth.of(2026, 3);
    private static final YearMonth PERIOD_TO = YearMonth.of(2026, 4);

    private static final Long ID = 1L;
    private static final boolean PASSED = true;

    public ResourcesCreateDto getResourcesCreateDto() {
        return ResourcesCreateDto.builder()
                .requestId(REQUEST_ID)
                .type(TYPE)
                .name(NAME)
                .surname(SURNAME)
                .cvUuid(CV_UUID)
                .periodFrom(PERIOD_FROM)
                .periodTo(PERIOD_TO)
                .build();
    }

    public ResourcesResponseDto getResourcesResponseDto() {
        return ResourcesResponseDto.builder()
                .id(ID)
                .requestId(REQUEST_ID)
                .passed(PASSED)
                .build();
    }
}
