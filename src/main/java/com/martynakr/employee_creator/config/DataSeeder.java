package com.martynakr.employee_creator.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.martynakr.employee_creator.config.factories.EmployeeFactory;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final EmployeeFactory employeeFactory;

    public DataSeeder(EmployeeFactory employeeFactory) {
        this.employeeFactory = employeeFactory;
    }

    @Override
    public void run(String... args) throws Exception {
        if (employeeFactory.isTableEmpty()) {
            for (int i = 0; i < 80; i++) {
                employeeFactory.create();
            }
        }
    }

}
