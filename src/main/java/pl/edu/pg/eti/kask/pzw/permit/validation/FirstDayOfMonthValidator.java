package pl.edu.pg.eti.kask.pzw.permit.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

/**
 * Checks the {@link FirstDayOfMonth} constraint.
 */
public class FirstDayOfMonthValidator implements ConstraintValidator<FirstDayOfMonth, LocalDate> {

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        return value == null || value.getDayOfMonth() == 1;
    }

}
