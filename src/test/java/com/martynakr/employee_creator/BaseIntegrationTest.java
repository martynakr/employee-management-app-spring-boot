package com.martynakr.employee_creator;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.mysql.MySQLContainer;

import com.martynakr.employee_creator.contract.ContractRepository;
import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;
import com.martynakr.employee_creator.department.DepartmentRepository;
import com.martynakr.employee_creator.department.entities.Department;
import com.martynakr.employee_creator.employee.EmployeeRepository;
import com.martynakr.employee_creator.employee.entities.Employee;

import io.restassured.RestAssured;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    static {
        MYSQL.start();
    }

    @LocalServerPort
    private int port;

    @Autowired
    protected EmployeeRepository employeeRepository;

    @Autowired
    protected ContractRepository contractRepository;

    @Autowired
    protected DepartmentRepository departmentRepository;

    @BeforeEach
    void setUpRestAssuredAndCleanDatabase() {
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        contractRepository.deleteAll();
        employeeRepository.deleteAll();
    }

    protected Employee saveEmployee(String firstName, String lastName, String personalEmail) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPersonalEmail(personalEmail);
        employee.setWorkEmail((firstName + "." + lastName + "@company.com").toLowerCase());
        return employeeRepository.save(employee);
    }

    protected Contract saveContract(Employee employee, LocalDate startDate, LocalDate endDate) {
        Contract contract = new Contract();
        contract.setEmployee(employee);
        contract.setDepartment(defaultDepartment());
        contract.setRole("Software Engineer");
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);
        contract.setContractType(endDate == null ? ContractType.PERMANENT : ContractType.CONTRACT);
        contract.setEmploymentBasis(EmploymentBasis.FULL_TIME);
        contract.setHoursPerWeek(38);
        contract.setSalary(new BigDecimal("85000.00"));
        return contractRepository.save(contract);
    }

    protected Department defaultDepartment() {
        return departmentRepository.findAll().getFirst();
    }
}
