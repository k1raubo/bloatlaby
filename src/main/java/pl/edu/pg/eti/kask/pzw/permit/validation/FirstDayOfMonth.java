package pl.edu.pg.eti.kask.pzw.permit.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = FirstDayOfMonthValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface FirstDayOfMonth {

    String message() default "{pl.edu.pg.eti.kask.pzw.permit.validation.FirstDayOfMonth.message}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
