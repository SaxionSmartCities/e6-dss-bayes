package nl.saxion.e6.dss.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import nl.saxion.e6.dss.filter.PeriodFilter;

public class PeriodValidator implements ConstraintValidator<ValidPeriod, PeriodFilter> {

    public boolean isValid(PeriodFilter filter, ConstraintValidatorContext context) {
        return filter.getSince() == null || filter.getUntil() == null || filter.getUntil().isAfter(filter.getSince());
    }

}