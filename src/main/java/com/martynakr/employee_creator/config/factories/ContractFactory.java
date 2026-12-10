package com.martynakr.employee_creator.config.factories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.martynakr.employee_creator.contract.ContractRepository;
import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.contract.entities.ContractType;
import com.martynakr.employee_creator.contract.entities.EmploymentBasis;
import com.martynakr.employee_creator.department.DepartmentRepository;
import com.martynakr.employee_creator.department.entities.Department;
import com.martynakr.employee_creator.employee.entities.Employee;

import net.datafaker.Faker;

@Component
@Profile("dev")
public class ContractFactory {

    private static final int FULL_TIME_HOURS = 38;

    private static final List<String> ROLE_LEVELS = List.of("Associate", "Specialist", "Senior Specialist",
            "Team Lead", "Manager");

    private final Faker faker = new Faker();
    private final ContractRepository contractRepository;
    private final DepartmentRepository departmentRepository;
    private List<Department> departments;

    public ContractFactory(ContractRepository contractRepository, DepartmentRepository departmentRepository) {
        this.contractRepository = contractRepository;
        this.departmentRepository = departmentRepository;
    }

    public boolean isTableEmpty() {
        return this.contractRepository.count() == 0;
    }

    public Contract create(Employee employee) {
        return create(employee, ContractFactoryOptions.builder().build());
    }

    public Contract create(Employee employee, ContractFactoryOptions options) {
        EmploymentBasis basis = options.employmentBasis != null ? options.employmentBasis : randomBasis();
        int hours = options.hoursPerWeek != null ? options.hoursPerWeek : randomHours(basis);
        LocalDate startDate = options.startDate != null ? options.startDate
                : LocalDate.now().minusDays(between(30, 1500));
        Department department = options.department != null ? options.department : randomDepartment();

        Contract contract = new Contract();
        contract.setEmployee(employee);
        contract.setDepartment(department);
        contract.setRole(options.role != null ? options.role : randomRole(department));
        contract.setStartDate(startDate);
        contract.setEndDate(options.endDate);
        contract.setContractType(options.contractType != null ? options.contractType
                : options.endDate == null ? ContractType.PERMANENT : ContractType.CONTRACT);
        contract.setEmploymentBasis(basis);
        contract.setHoursPerWeek(hours);
        contract.setSalary(options.salary != null ? options.salary : randomSalary(hours));
        return this.contractRepository.save(contract);
    }

    public List<Contract> createHistory(Employee employee) {
        List<Contract> contracts = new ArrayList<>();
        int scenario = between(0, 100);

        // 10%: no contracts
        if (scenario < 10) {
            return contracts;
        }

        LocalDate today = LocalDate.now();
        LocalDate currentStart;
        LocalDate currentEnd;

        // 45%: permanent, no end date
        if (scenario < 55) {
            currentStart = today.minusDays(between(30, 1500));
            currentEnd = null;
        // 15%: fixed term expiring in the next 30 days
        } else if (scenario < 70) {
            currentEnd = today.plusDays(between(1, 31));
            currentStart = currentEnd.minusDays(between(180, 730));
        // 20%: fixed term ending in 2-12 months
        } else if (scenario < 90) {
            currentEnd = today.plusDays(between(60, 365));
            currentStart = today.minusDays(between(30, 365));
        // 10%: ended in the last 4 months, no active contract
        } else {
            currentEnd = today.minusDays(between(1, 120));
            currentStart = currentEnd.minusDays(between(180, 730));
        }

        contracts.add(create(employee, ContractFactoryOptions.builder()
                .startDate(currentStart)
                .endDate(currentEnd)
                .build()));

        LocalDate nextStart = currentStart;
        int previousContracts = between(0, 3);
        for (int i = 0; i < previousContracts; i++) {
            LocalDate end = nextStart.minusDays(between(1, 45));
            LocalDate start = end.minusDays(between(180, 730));
            contracts.add(create(employee, ContractFactoryOptions.builder()
                    .startDate(start)
                    .endDate(end)
                    .contractType(ContractType.CONTRACT)
                    .build()));
            nextStart = start;
        }

        return contracts;
    }

    private Department randomDepartment() {
        if (this.departments == null) {
            this.departments = this.departmentRepository.findAll();
        }
        if (this.departments.isEmpty()) {
            throw new IllegalStateException("No departments found, cannot seed contracts");
        }
        return this.departments.get(between(0, this.departments.size()));
    }

    private String randomRole(Department department) {
        return department.getName() + " " + ROLE_LEVELS.get(between(0, ROLE_LEVELS.size()));
    }

    private EmploymentBasis randomBasis() {
        return between(0, 100) < 75 ? EmploymentBasis.FULL_TIME : EmploymentBasis.PART_TIME;
    }

    private int randomHours(EmploymentBasis basis) {
        return basis == EmploymentBasis.FULL_TIME ? FULL_TIME_HOURS : between(15, 31);
    }

    private BigDecimal randomSalary(int hours) {
        int fullTimeSalary = between(55, 151) * 1000;
        long salary = Math.round((double) fullTimeSalary * hours / FULL_TIME_HOURS / 100) * 100;
        return BigDecimal.valueOf(salary).setScale(2);
    }

    private int between(int min, int maxExclusive) {
        return this.faker.number().numberBetween(min, maxExclusive);
    }
}
