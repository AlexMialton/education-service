package by.javaguru.education.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.Year;

public class DateUpperLimitFromCurrentYearValidator
        implements ConstraintValidator<DateUpperLimitFromCurrentYearValidation, LocalDate> {

    private long increment;

    @Override
    public void initialize(DateUpperLimitFromCurrentYearValidation constraintAnnotation) {
        this.increment = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        Year maxYear = Year.now().plusYears(increment);
        LocalDate maxDate = LocalDate.of(maxYear.getValue(), 12, 31);
        return value.isBefore(maxDate) || value.equals(maxDate);
    }
}
