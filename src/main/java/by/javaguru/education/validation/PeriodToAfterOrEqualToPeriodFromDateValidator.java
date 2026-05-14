package by.javaguru.education.validation;

import by.javaguru.education.api.dto.EducationRequestDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PeriodToAfterOrEqualToPeriodFromDateValidator
        implements ConstraintValidator<PeriodToAfterOrEqualToPeriodFromValidation, EducationRequestDto> {

    @Override
    public boolean isValid(EducationRequestDto value, ConstraintValidatorContext context) {
        if (value == null) return true;

        if (value.periodTo() != null && value.periodFrom() != null) {
            return value.periodFrom().isBefore(value.periodTo())
                    || value.periodFrom().equals(value.periodTo());
        }
        return true;
    }
}
