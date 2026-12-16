package com.martynakr.employee_creator.contract;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.martynakr.employee_creator.BaseIntegrationTest;
import com.martynakr.employee_creator.contract.entities.Contract;
import com.martynakr.employee_creator.employee.entities.Employee;

class ContractControllerTest extends BaseIntegrationTest {

    @Test
    void getContract_returnsContractWithEmployeeAndSalary() {
        Employee ada = saveEmployee("Ada", "Lovelace", "ada@example.com");
        Contract contract = saveContract(ada, LocalDate.of(2025, 1, 1), null);

        given()
                .when()
                .get("/contracts/{id}", contract.getId())
                .then()
                .statusCode(200)
                .body("id", equalTo(contract.getId().intValue()))
                .body("role", equalTo("Software Engineer"))
                .body("department.name", equalTo(defaultDepartment().getName()))
                .body("startDate", equalTo("2025-01-01"))
                .body("contractType", equalTo("PERMANENT"))
                .body("employmentBasis", equalTo("FULL_TIME"))
                .body("hoursPerWeek", equalTo(38))
                .body("salary", equalTo(85000.00f))
                .body("employee.id", equalTo(ada.getId().intValue()))
                .body("employee.firstName", equalTo("Ada"));
    }

    @Test
    void getContract_whenMissing_returns404() {
        given()
                .when()
                .get("/contracts/{id}", 999999)
                .then()
                .statusCode(404)
                .body("message", equalTo("Contract with id: 999999 not found"));
    }

    @Test
    void getAllContracts_returnsPageWithEmployee() {
        Employee ada = saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveContract(ada, LocalDate.of(2025, 1, 1), null);

        given()
                .when()
                .get("/contracts")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("content[0].startDate", equalTo("2025-01-01"))
                .body("content[0].contractType", equalTo("PERMANENT"))
                .body("content[0].expiringSoon", equalTo(false))
                .body("content[0].employee.id", equalTo(ada.getId().intValue()))
                .body("content[0].employee.firstName", equalTo("Ada"))
                .body("content[0].employee.lastName", equalTo("Lovelace"))
                .body("page.size", equalTo(10))
                .body("page.totalElements", equalTo(1));
    }

    @Test
    void getAllContracts_sortsByStartDateNewestFirstByDefault() {
        Employee ada = saveEmployee("Ada", "Lovelace", "ada@example.com");
        Employee grace = saveEmployee("Grace", "Hopper", "grace@example.com");
        saveContract(ada, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31));
        saveContract(grace, LocalDate.of(2025, 1, 1), null);
        saveContract(ada, LocalDate.of(2024, 1, 1), null);

        given()
                .when()
                .get("/contracts")
                .then()
                .statusCode(200)
                .body("content.startDate", contains("2025-01-01", "2024-01-01", "2023-01-01"));
    }

    @Test
    void getAllContracts_isPaginated() {
        Employee ada = saveEmployee("Ada", "Lovelace", "ada@example.com");
        for (int year = 2020; year < 2025; year++) {
            saveContract(ada, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        }

        given()
                .queryParam("size", 2)
                .queryParam("page", 2)
                .when()
                .get("/contracts")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("content[0].startDate", equalTo("2020-01-01"))
                .body("page.number", equalTo(2))
                .body("page.totalElements", equalTo(5))
                .body("page.totalPages", equalTo(3));
    }

    @Test
    void getAllContracts_whenNone_returnsEmptyPage() {
        given()
                .when()
                .get("/contracts")
                .then()
                .statusCode(200)
                .body("content", empty())
                .body("page.totalElements", equalTo(0));
    }
}
