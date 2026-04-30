package by.javaguru.education.util;

import by.javaguru.education.usecases.dto.AvailabilityRequestDto;
import by.javaguru.education.usecases.dto.AvailabilityResponseDto;
import java.time.LocalDate;
import java.util.UUID;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ResourcesTestData {

    private static final Long REQUEST_ID = 1L;
    private static final String TYPE = "education";
    private static final String NAME = "Ivan";
    private static final String SURNAME = "Ivanov";
    private static final UUID CV_UUID = UUID.fromString("d82e19a3-5c4b-4b1a-8f7d-2b9c0a1d3e4f");
    private static final LocalDate PERIOD_FROM = LocalDate.of(2026, 3, 1);
    private static final LocalDate PERIOD_TO = LocalDate.of(2026, 4, 1);

    private static final Long ID = 1L;
    private static final boolean PASSED = true;

    public AvailabilityRequestDto getResourcesCreateDto() {
        return AvailabilityRequestDto.builder()
                .requestId(REQUEST_ID)
                .type(TYPE)
                .name(NAME)
                .surname(SURNAME)
                .cvUuid(CV_UUID)
                .periodFrom(PERIOD_FROM)
                .periodTo(PERIOD_TO)
                .build();
    }

    public AvailabilityResponseDto getResourcesResponseDto() {
        return AvailabilityResponseDto.builder()
                .id(ID)
                .requestId(REQUEST_ID)
                .passed(PASSED)
                .build();
    }
}
