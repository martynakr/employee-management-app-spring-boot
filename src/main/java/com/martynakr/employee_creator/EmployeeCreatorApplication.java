package com.martynakr.employee_creator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Employee Management App"))
public class EmployeeCreatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmployeeCreatorApplication.class, args);
	}

}
