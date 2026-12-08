package com.martynakr.employee_creator.employee;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.martynakr.employee_creator.common.exceptions.ConflictException;
import com.martynakr.employee_creator.common.exceptions.NotFoundException;
import com.martynakr.employee_creator.employee.dtos.CreateEmployeeDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeDetailsDto;
import com.martynakr.employee_creator.employee.dtos.EmployeeSummaryDto;
import com.martynakr.employee_creator.employee.entities.Employee;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository repo) {
        this.employeeRepository = repo;
    }

    public Page<EmployeeSummaryDto> getAll(String search, Pageable pageable) {
        if (search == null || search.isBlank()) {
            return EmployeeSummaryDto.from(this.employeeRepository.findAll(pageable));
        }

        String term = search.trim();
        Page<Employee> employees = this.employeeRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(term, term, pageable);
        return EmployeeSummaryDto.from(employees);
    }

    public Employee getById(Long id) {
        Optional<Employee> foundEmployee = this.employeeRepository.findByIdWithContracts(id);

        if (foundEmployee.isEmpty()) {
            throw new NotFoundException("Employee with id: " + id + " not found");
        }
        Employee employee = foundEmployee.get();

        return employee;

    }

    public EmployeeSummaryDto create(CreateEmployeeDto data) {
        if (this.employeeRepository.existsByPersonalEmail(data.getPersonalEmail())) {
            throw new ConflictException("Employee with personal email " + data.getPersonalEmail() + " already exists");
        }

        String email = createUniqueWorkEmail(data.getFirstName(), data.getLastName());

        Employee newEmployee = new Employee();
        newEmployee.setFirstName(data.getFirstName());
        newEmployee.setLastName(data.getLastName());
        newEmployee.setWorkEmail(email);
        newEmployee.setPersonalEmail(data.getPersonalEmail());
        Employee saved = this.employeeRepository.save(newEmployee);
        return EmployeeSummaryDto.from(saved);
    }

    public String createUniqueWorkEmail(String firstName, String lastName) {

        int i = 0;
        String email;
        String first = toEmailPart(firstName);
        String last = toEmailPart(lastName);

        do {
            String suffix = i == 0 ? "" : String.valueOf(i);
            email = String.format("%s.%s%s@company.com", first, last, suffix);
            i++;
        } while (this.employeeRepository.existsByWorkEmail(email));
        return email;

    }

    private String toEmailPart(String name) {
        return Normalizer.normalize(name, Normalizer.Form.NFD)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

}
