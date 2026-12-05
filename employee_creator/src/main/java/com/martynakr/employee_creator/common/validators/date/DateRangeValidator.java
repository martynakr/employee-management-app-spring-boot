package com.martynakr.employee_creator.common.validators.date;

import com.martynakr.employee_creator.contract.entities.dtos.CreateContractDto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, CreateContractDto> {

    @Override
    public boolean isValid(CreateContractDto value, ConstraintValidatorContext context) {
        // missing dates are handled by @NotNull on the fields
        if (value == null || value.getStartDate() == null || value.getEndDate() == null) {
            return true;
        }

        if (value.getStartDate().isBefore(value.getEndDate())) {
            return true;
        }

        context.disableDefaultConstraintViolation();

        context
                .buildConstraintViolationWithTemplate("must be before end date")
                .addPropertyNode("startDate")
                .addConstraintViolation();

        return false;
    }

}
