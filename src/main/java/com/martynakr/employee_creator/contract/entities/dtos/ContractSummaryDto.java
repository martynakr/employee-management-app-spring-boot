package com.martynakr.employee_creator.contract.entities.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.domain.Page;

import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;
import com.martynakr.employee_creator.department.dtos.DepartmentDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeSummaryDto;

public record ContractSummaryDto(Long id,
        DepartmentDto department,
        String role,
        LocalDate startDate,
        LocalDate endDate,
        ContractType contractType,
        EmploymentBasis employmentBasis,
        Integer hoursPerWeek,
        BigDecimal salary,
        boolean active,
        boolean expiringSoon,
        EmployeeSummaryDto employee) {

    public static ContractSummaryDto from(Contract contract) {
        return new ContractSummaryDto(contract.getId(), DepartmentDto.from(contract.getDepartment()),
                contract.getRole(), contract.getStartDate(), contract.getEndDate(),
                contract.getContractType(), contract.getEmploymentBasis(), contract.getHoursPerWeek(),
                contract.getSalary(), contract.isActive(), contract.isExpiringSoon(), EmployeeSummaryDto.from(contract.getEmployee()));
    }

    public static Page<ContractSummaryDto> from(Page<Contract> contracts) {
        return contracts.map(ContractSummaryDto::from);
    }
}
