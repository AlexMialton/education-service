package by.javaguru.education.usecases.dto;

import by.javaguru.education.persistence.util.RequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record EducationStatusUpdateDto(
        @NotNull(message = "Status must not be null") @Schema(defaultValue = "CREATED", description = """
                        Status from [CREATED,
                            BUDGET_FAILED,
                            BUDGET_ALLOCATED,
                            RESOURCES_FAILED,
                            RESOURCES_PASSED,
                            APPROVED,
                            SUCCESS,
                            CANCEL,
                            FINISHED]""")
        RequestStatus status) {}
