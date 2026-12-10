package com.martynakr.employee_creator.contract.entities.dtos;

import java.time.LocalDate;

import com.martynakr.employee_creator.common.validators.date.ValidDateRange;
import com.martynakr.employee_creator.common.validators.enums.ValueOfEnum;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@ValidDateRange
public class CreateContractDto {

    @NotNull
    private Long departmentId;

    @NotBlank
    @Size(max = 100)
    private String role;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull
    @Min(1)
    private Integer hoursPerWeek;

    @NotNull
    @DecimalMin(value = "25.0", inclusive = true)
    private BigDecimal salary;

    @NotNull
    @ValueOfEnum(enumClass = ContractType.class)
    private String contractType;

    @NotNull
    @ValueOfEnum(enumClass = EmploymentBasis.class)
    private String employmentBasis;

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getRole() {
        return role;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Integer getHoursPerWeek() {
        return hoursPerWeek;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getContractType() {
        return contractType;
    }

    public String getEmploymentBasis() {
        return employmentBasis;
    }

}
