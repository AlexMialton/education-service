package by.javaguru.education.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EducationPeriodValidator implements ConstraintValidator<ValidEducationPeriod, DateRangeHolder> {

    @Override
    public boolean isValid(DateRangeHolder dto, ConstraintValidatorContext context) {
        if (dto.periodFrom() == null || dto.periodTo() == null) {
            return true;
        }

        return dto.periodTo().isAfter(dto.periodFrom());
    }
}
