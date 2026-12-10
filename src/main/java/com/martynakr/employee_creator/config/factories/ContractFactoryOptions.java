package com.martynakr.employee_creator.config.factories;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;
import com.martynakr.employee_creator.department.entities.Department;

public class ContractFactoryOptions {
    Department department;
    String role;
    LocalDate startDate;
    LocalDate endDate;
    ContractType contractType;
    EmploymentBasis employmentBasis;
    Integer hoursPerWeek;
    BigDecimal salary;

    private ContractFactoryOptions(Builder builder) {
        this.department = builder.department;
        this.role = builder.role;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.contractType = builder.contractType;
        this.employmentBasis = builder.employmentBasis;
        this.hoursPerWeek = builder.hoursPerWeek;
        this.salary = builder.salary;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        Department department;
        String role;
        LocalDate startDate;
        LocalDate endDate;
        ContractType contractType;
        EmploymentBasis employmentBasis;
        Integer hoursPerWeek;
        BigDecimal salary;

        public Builder department(Department department) {
            this.department = department;
            return this;
        }

        public Builder role(String role) {
            this.role = role;
            return this;
        }

        public Builder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public Builder contractType(ContractType contractType) {
            this.contractType = contractType;
            return this;
        }

        public Builder employmentBasis(EmploymentBasis employmentBasis) {
            this.employmentBasis = employmentBasis;
            return this;
        }

        public Builder hoursPerWeek(Integer hoursPerWeek) {
            this.hoursPerWeek = hoursPerWeek;
            return this;
        }

        public Builder salary(BigDecimal salary) {
            this.salary = salary;
            return this;
        }

        public ContractFactoryOptions build() {
            return new ContractFactoryOptions(this);
        }
    }
}
