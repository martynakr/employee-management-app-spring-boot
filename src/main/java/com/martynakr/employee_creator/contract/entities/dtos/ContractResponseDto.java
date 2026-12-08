package com.martynakr.employee_creator.contract.entities.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;

public record ContractResponseDto(Long id,
        LocalDate startDate,
        LocalDate endDate,
        ContractType contractType,
        EmploymentBasis employmentBasis,
        Integer hoursPerWeek,
        BigDecimal salary,
        boolean expiringSoon) {

    public static ContractResponseDto from(Contract contract) {
        return new ContractResponseDto(contract.getId(), contract.getStartDate(), contract.getEndDate(),
                contract.getContractType(), contract.getEmploymentBasis(), contract.getHoursPerWeek(),
                contract.getSalary(), contract.isExpiringSoon());
    }
}
