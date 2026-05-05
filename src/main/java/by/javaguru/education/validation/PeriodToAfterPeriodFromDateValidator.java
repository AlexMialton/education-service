package by.javaguru.education.validation;

import by.javaguru.education.usecases.util.Periodic;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;

public class PeriodToAfterPeriodFromDateValidator
        implements ConstraintValidator<PeriodToAfterPeriodFromValidation, Periodic<LocalDate>> {

    @Override
    public boolean isValid(Periodic<LocalDate> value, ConstraintValidatorContext context) {
        if (value == null) return true;

        if (value.periodTo() != null && value.periodFrom() != null) {
            return value.periodFrom().isBefore(value.periodTo());
        }
        return true;
    }
}
