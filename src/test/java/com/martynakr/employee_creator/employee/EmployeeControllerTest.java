package com.martynakr.employee_creator.employee;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.martynakr.employee_creator.BaseIntegrationTest;
import com.martynakr.employee_creator.employee.entities.Employee;

import io.restassured.http.ContentType;

class EmployeeControllerTest extends BaseIntegrationTest {

    @Test
    void getAllEmployees_returnsPageOfEmployees() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Alan", "Turing", "alan@example.com");

        given()
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(2))
                .body("content.personalEmail", hasItem("ada@example.com"))
                .body("content.personalEmail", hasItem("alan@example.com"))
                .body("page.size", equalTo(10))
                .body("page.number", equalTo(0))
                .body("page.totalElements", equalTo(2))
                .body("page.totalPages", equalTo(1));
    }

    @Test
    void getEmployee_returnsEmployeeWithContracts() {
        Employee employee = saveEmployee("Ada", "Lovelace", "ada@example.com");

        given()
                .when()
                .get("/employees/{id}", employee.getId())
                .then()
                .statusCode(200)
                .body("id", equalTo(employee.getId().intValue()))
                .body("firstName", equalTo("Ada"))
                .body("lastName", equalTo("Lovelace"))
                .body("workEmail", equalTo("Ada.Lovelace@company.com"))
                .body("contracts", empty());
    }

    @Test
    void getEmployee_whenMissing_returns404() {
        given()
                .when()
                .get("/employees/{id}", 999999)
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Employee with id: 999999 not found"))
                .body("path", equalTo("/employees/999999"));
    }

    @Test
    void createEmployee_returns201AndPersistsEmployee() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", "Grace",
                        "lastName", "Hopper",
                        "personalEmail", "grace@example.com"))
                .when()
                .post("/employees")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("firstName", equalTo("Grace"))
                .body("lastName", equalTo("Hopper"))
                .body("personalEmail", equalTo("grace@example.com"))
                .body("workEmail", equalTo("Grace.Hopper@company.com"))
                .extract()
                .path("id");

        assertThat(employeeRepository.findById(id.longValue())).isPresent();
    }

    @Test
    void createEmployee_withExistingWorkEmail_addsNumberSuffix() {
        saveEmployee("Grace", "Hopper", "grace@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", "Grace",
                        "lastName", "Hopper",
                        "personalEmail", "other.grace@example.com"))
                .when()
                .post("/employees")
                .then()
                .statusCode(201)
                .body("workEmail", equalTo("Grace.Hopper1@company.com"));
    }

    @Test
    void createEmployee_withInvalidBody_returns400WithFieldErrors() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", "",
                        "personalEmail", "not-an-email"))
                .when()
                .post("/employees")
                .then()
                .statusCode(400)
                .body("message", equalTo("Dto validation failed"))
                .body("details", hasKey("firstName"))
                .body("details", hasKey("lastName"))
                .body("details", hasKey("personalEmail"));

        assertThat(employeeRepository.count()).isZero();
    }

    @Test
    void createEmployee_withDuplicatePersonalEmail_returns409() {
        saveEmployee("Grace", "Hopper", "grace@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", "Someone",
                        "lastName", "Else",
                        "personalEmail", "grace@example.com"))
                .when()
                .post("/employees")
                .then()
                .statusCode(409)
                .body("status", equalTo(409));

        assertThat(employeeRepository.count()).isEqualTo(1);
    }
}
