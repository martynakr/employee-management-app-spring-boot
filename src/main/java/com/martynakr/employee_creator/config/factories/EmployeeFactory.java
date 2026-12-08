package com.martynakr.employee_creator.config.factories;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.github.javafaker.Faker;
import com.martynakr.employee_creator.employee.EmployeeRepository;
import com.martynakr.employee_creator.employee.EmployeeService;
import com.martynakr.employee_creator.employee.entities.Employee;

@Component
@Profile("dev")
public class EmployeeFactory {

    private Faker faker = new Faker();
    private final EmployeeRepository employeeRepository;
    private final EmployeeService employeeService;

    public EmployeeFactory(EmployeeRepository employeeRepository, EmployeeService employeeService) {
        this.employeeRepository = employeeRepository;
        this.employeeService = employeeService;
    }

    public boolean isTableEmpty() {
        return this.employeeRepository.count() == 0;
    }

    public Employee create() {
        EmployeeFactoryOptions options = EmployeeFactoryOptions.builder().build();
        return create(options);
    }

    public Employee create(EmployeeFactoryOptions options) {
        Employee employee = new Employee();
        String firstName = options.firstName != null ? options.firstName : faker.name().firstName();
        String lastName = options.lastName != null ? options.lastName : faker.name().lastName();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPersonalEmail(
                options.personalEmail != null ? options.personalEmail : uniquePersonalEmail());

        employee.setWorkEmail(options.workEmail != null ? options.workEmail
                : this.employeeService.createUniqueWorkEmail(firstName, lastName));
        this.employeeRepository.saveAndFlush(employee);
        return employee;
    }

    private String uniquePersonalEmail() {
        String email;
        do {
            email = faker.internet().emailAddress();
        } while (this.employeeRepository.existsByPersonalEmail(email));
        return email;
    }

}
