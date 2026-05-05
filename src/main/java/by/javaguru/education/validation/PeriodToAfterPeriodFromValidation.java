package by.javaguru.education.validation;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Target({FIELD, PARAMETER, TYPE_USE})
@Retention(RUNTIME)
@Documented
@Constraint(validatedBy = {PeriodToAfterPeriodFromYearValidator.class, PeriodToAfterPeriodFromDateValidator.class})
public @interface PeriodToAfterPeriodFromValidation {

    String message() default "Field `periodTo` should be later than `periodFrom`";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
