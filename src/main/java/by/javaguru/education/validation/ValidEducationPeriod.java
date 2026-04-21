package by.javaguru.education.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EducationPeriodValidator.class)
@Documented
public @interface ValidEducationPeriod {

    String message() default "PeriodTo must be after periodFrom";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
