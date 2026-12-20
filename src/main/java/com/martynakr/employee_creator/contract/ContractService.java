package com.martynakr.employee_creator.contract;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.martynakr.employee_creator.common.exceptions.ConflictException;
import com.martynakr.employee_creator.common.exceptions.NotFoundException;
import com.martynakr.employee_creator.common.exceptions.ServiceValidationException;
import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;
import com.martynakr.employee_creator.contract.entities.dtos.ContractResponseDto;
import com.martynakr.employee_creator.contract.entities.dtos.ContractSummaryDto;
import com.martynakr.employee_creator.contract.entities.dtos.CreateContractDto;
import com.martynakr.employee_creator.department.DepartmentRepository;
import com.martynakr.employee_creator.department.entities.Department;
import com.martynakr.employee_creator.employee.EmployeeRepository;
import com.martynakr.employee_creator.employee.entities.Employee;

@Service
public class ContractService {

    private final ContractRepository contractRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public ContractService(ContractRepository contractRepository, EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository) {
        this.contractRepository = contractRepository;
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    public Page<ContractSummaryDto> getAll(Pageable pageable) {
        return ContractSummaryDto.from(this.contractRepository.findAll(pageable));
    }

    public ContractSummaryDto getById(Long id) {
        return this.contractRepository.findWithEmployeeAndDepartmentById(id)
                .map(ContractSummaryDto::from)
                .orElseThrow(() -> new NotFoundException("Contract with id: " + id + " not found"));
    }

    @Transactional
    public ContractResponseDto create(Long employeeId, CreateContractDto data) {
        ContractType contractType = ContractType.valueOf(data.getContractType());
        validateEndDate(contractType, data.getEndDate());

        Employee employee = this.employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee with id: " + employeeId + " not found"));

        Department department = this.departmentRepository.findById(data.getDepartmentId())
                .orElseThrow(() -> new NotFoundException(
                        "Department with id: " + data.getDepartmentId() + " not found"));

        if (this.contractRepository.hasOverlappingContract(employeeId, data.getStartDate(), data.getEndDate())) {
            throw new ConflictException("Employee with id: " + employeeId
                    + " already has a contract overlapping these dates");
        }

        Contract contract = new Contract();
        contract.setEmployee(employee);
        contract.setDepartment(department);
        contract.setRole(data.getRole().trim());
        contract.setStartDate(data.getStartDate());
        contract.setEndDate(data.getEndDate());
        contract.setContractType(contractType);
        contract.setEmploymentBasis(EmploymentBasis.valueOf(data.getEmploymentBasis()));
        contract.setHoursPerWeek(data.getHoursPerWeek());
        contract.setSalary(data.getSalary());

        return ContractResponseDto.from(this.contractRepository.save(contract));
    }

    private void validateEndDate(ContractType contractType, LocalDate endDate) {
        if (contractType == ContractType.PERMANENT && endDate != null) {
            throw new ServiceValidationException("Permanent contracts can't have an end date");
        }

        if (contractType == ContractType.CONTRACT && endDate == null) {
            throw new ServiceValidationException("Fixed-term contracts must have an end date");
        }
    }
}
