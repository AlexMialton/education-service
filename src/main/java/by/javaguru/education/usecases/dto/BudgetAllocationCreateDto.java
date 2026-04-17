package by.javaguru.education.usecases.dto;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record BudgetAllocationCreateDto(Long requestId, String type, BigDecimal budget) {}
