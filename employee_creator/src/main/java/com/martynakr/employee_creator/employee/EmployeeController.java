package com.martynakr.employee_creator.employee;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.martynakr.employee_creator.employee.dtos.CreateEmployeeDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeDetailsDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeSummaryDto;
import com.martynakr.employee_creator.employee.entities.Employee;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/employees")
@Tag(name = "employees", description = "Employees endpoint")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ResponseEntity<Page<EmployeeSummaryDto>> getAllEmployees(@PageableDefault(size = 10) Pageable pageable) {
        Page<EmployeeSummaryDto> employeePage = this.employeeService.getAll(pageable);
        return ResponseEntity.ok(employeePage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDetailsDto> getEmployee(@PathVariable Long id) {
        Employee emp = this.employeeService.getById(id);
        return ResponseEntity.ok(EmployeeDetailsDto.of(emp));
    }

    @PostMapping
    public ResponseEntity<EmployeeSummaryDto> createEmployee(@Valid @RequestBody CreateEmployeeDto data) {
        EmployeeSummaryDto created = this.employeeService.create(data);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

}
