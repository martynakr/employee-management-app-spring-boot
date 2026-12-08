package com.martynakr.employee_creator.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.martynakr.employee_creator.config.factories.ContractFactory;
import com.martynakr.employee_creator.config.factories.EmployeeFactory;
import com.martynakr.employee_creator.employee.EmployeeRepository;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final EmployeeFactory employeeFactory;
    private final ContractFactory contractFactory;
    private final EmployeeRepository employeeRepository;

    public DataSeeder(EmployeeFactory employeeFactory, ContractFactory contractFactory,
            EmployeeRepository employeeRepository) {
        this.employeeFactory = employeeFactory;
        this.contractFactory = contractFactory;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (employeeFactory.isTableEmpty()) {
            for (int i = 0; i < 80; i++) {
                employeeFactory.create();
            }
        }

        if (contractFactory.isTableEmpty()) {
            employeeRepository.findAll().forEach(contractFactory::createHistory);
        }
    }

}
