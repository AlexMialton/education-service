package by.javaguru.education.api.dto;

import by.javaguru.jdmik17.common.RequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record StatusUpdateDto(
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
