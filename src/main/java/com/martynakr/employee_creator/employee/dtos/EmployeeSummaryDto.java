package com.martynakr.employee_creator.employee.dtos;

import org.springframework.data.domain.Page;

import com.martynakr.employee_creator.employee.entities.Employee;

public record EmployeeSummaryDto(Long id,
        String firstName,
        String lastName,
        String personalEmail,
        String workEmail) {

    public static EmployeeSummaryDto from(Employee employee) {
        return new EmployeeSummaryDto(employee.getId(), employee.getFirstName(), employee.getLastName(),
                employee.getPersonalEmail(), employee.getWorkEmail());
    }

    public static Page<EmployeeSummaryDto> from(Page<Employee> employees) {
        return employees.map(EmployeeSummaryDto::from);
    }
}