package com.martynakr.employee_creator.employee;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.martynakr.employee_creator.contract.ContractService;
import com.martynakr.employee_creator.contract.entities.dtos.ContractResponseDto;
import com.martynakr.employee_creator.contract.entities.dtos.CreateContractDto;
import com.martynakr.employee_creator.employee.dtos.CreateEmployeeDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeDetailsDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeSummaryDto;
import com.martynakr.employee_creator.employee.entities.Employee;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/employees")
@Tag(name = "employees", description = "Employees endpoint")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final ContractService contractService;

    public EmployeeController(EmployeeService employeeService, ContractService contractService) {
        this.employeeService = employeeService;
        this.contractService = contractService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<EmployeeSummaryDto>> getAllEmployees(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = { "firstName", "lastName" }) Pageable pageable) {
        Page<EmployeeSummaryDto> employeePage = this.employeeService.getAll(search, pageable);
        return ResponseEntity.ok(new PagedModel<>(employeePage));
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

    @PostMapping("/{id}/contracts")
    public ResponseEntity<ContractResponseDto> createContract(@PathVariable Long id,
            @Valid @RequestBody CreateContractDto data) {
        ContractResponseDto created = this.contractService.create(id, data);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

}
