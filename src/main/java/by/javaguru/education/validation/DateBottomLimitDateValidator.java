package by.javaguru.education.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateBottomLimitDateValidator implements ConstraintValidator<DateBottomLimitValidation, LocalDate> {

    private String min;

    @Override
    public void initialize(DateBottomLimitValidation constraintAnnotation) {
        this.min = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null || "".equals(min)) {
            return true;
        }
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate minDate = LocalDate.parse(min, dateTimeFormatter);
        return value.isAfter(minDate) || value.equals(minDate);
    }
}
