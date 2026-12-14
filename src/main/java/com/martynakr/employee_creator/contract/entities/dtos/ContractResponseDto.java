package com.martynakr.employee_creator.contract.entities.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;
import com.martynakr.employee_creator.department.dtos.DepartmentDto;

public record ContractResponseDto(Long id,
        DepartmentDto department,
        String role,
        LocalDate startDate,
        LocalDate endDate,
        ContractType contractType,
        EmploymentBasis employmentBasis,
        Integer hoursPerWeek,
        BigDecimal salary,
        boolean active,
        boolean expiringSoon) {

    public static ContractResponseDto from(Contract contract) {
        return new ContractResponseDto(contract.getId(), DepartmentDto.from(contract.getDepartment()),
                contract.getRole(), contract.getStartDate(), contract.getEndDate(),
                contract.getContractType(), contract.getEmploymentBasis(), contract.getHoursPerWeek(),
                contract.getSalary(), contract.isActive(), contract.isExpiringSoon());
    }
}
