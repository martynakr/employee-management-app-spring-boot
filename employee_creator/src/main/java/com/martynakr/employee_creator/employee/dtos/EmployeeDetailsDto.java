package com.martynakr.employee_creator.employee.dtos;

import java.util.List;

import com.martynakr.employee_creator.contract.entities.dtos.ContractResponseDto;
import com.martynakr.employee_creator.employee.entities.Employee;

public record EmployeeDetailsDto(Long id,
        String firstName,
        String lastName,
        String personalEmail,
        String workEmail,
        List<ContractResponseDto> contracts) {

    public static EmployeeDetailsDto of(Employee employee) {
        return new EmployeeDetailsDto(employee.getId(), employee.getFirstName(), employee.getLastName(),
                employee.getPersonalEmail(), employee.getWorkEmail(),
                employee.getContracts().stream().map(ContractResponseDto::from).toList());
    }

}