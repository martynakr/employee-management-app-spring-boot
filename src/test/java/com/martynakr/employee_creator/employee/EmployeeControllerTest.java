package com.martynakr.employee_creator.employee;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import java.time.LocalDate;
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
    void getAllEmployees_searchByFirstName_returnsMatches() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Alan", "Turing", "alan@example.com");
        saveEmployee("Grace", "Hopper", "grace@example.com");

        given()
                .queryParam("search", "al")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("content[0].firstName", equalTo("Alan"))
                .body("page.totalElements", equalTo(1));
    }

    @Test
    void getAllEmployees_searchByLastName_returnsMatches() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Grace", "Hopper", "grace@example.com");

        given()
                .queryParam("search", "hop")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("content[0].lastName", equalTo("Hopper"));
    }

    @Test
    void getAllEmployees_searchMatchesFirstOrLastName() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Grace", "Adams", "grace@example.com");
        saveEmployee("Alan", "Turing", "alan@example.com");

        given()
                .queryParam("search", "ada")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(2))
                .body("content.firstName", hasItem("Ada"))
                .body("content.firstName", hasItem("Grace"));
    }

    @Test
    void getAllEmployees_searchIsCaseInsensitiveAndTrimmed() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");

        given()
                .queryParam("search", "  LOVE  ")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("content[0].lastName", equalTo("Lovelace"));
    }

    @Test
    void getAllEmployees_searchWithNoMatches_returnsEmptyPage() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");

        given()
                .queryParam("search", "zzz")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", empty())
                .body("page.totalElements", equalTo(0));
    }

    @Test
    void getAllEmployees_blankSearch_returnsAllEmployees() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Alan", "Turing", "alan@example.com");

        given()
                .queryParam("search", "   ")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(2));
    }

    @Test
    void getAllEmployees_searchTreatsWildcardsAsText() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");

        given()
                .queryParam("search", "%")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", empty());
    }

    @Test
    void getAllEmployees_searchIsPaginated() {
        for (int i = 0; i < 3; i++) {
            saveEmployee("Sam" + i, "Smith", "sam" + i + "@example.com");
        }
        saveEmployee("Ada", "Lovelace", "ada@example.com");

        given()
                .queryParam("search", "smith")
                .queryParam("size", 2)
                .queryParam("page", 1)
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("page.number", equalTo(1))
                .body("page.totalElements", equalTo(3))
                .body("page.totalPages", equalTo(2));
    }

    @Test
    void getAllEmployees_sortsByNameAscendingByDefault() {
        saveEmployee("Grace", "Hopper", "grace@example.com");
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Ada", "Byron", "byron@example.com");

        given()
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content.lastName", contains("Byron", "Lovelace", "Hopper"));
    }

    @Test
    void getAllEmployees_sortsByNameDescending() {
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Grace", "Hopper", "grace@example.com");
        saveEmployee("Ada", "Byron", "byron@example.com");

        given()
                .queryParam("sort", "firstName,desc")
                .queryParam("sort", "lastName,desc")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content.lastName", contains("Hopper", "Lovelace", "Byron"));
    }

    @Test
    void getAllEmployees_sortsSearchResults() {
        saveEmployee("Alan", "Turing", "alan@example.com");
        saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveEmployee("Grace", "Hopper", "grace@example.com");

        given()
                .queryParam("search", "a")
                .queryParam("sort", "firstName,desc")
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .body("content.firstName", contains("Grace", "Alan", "Ada"));
    }

    @Test
    void getAllEmployees_sortByUnknownProperty_returns400() {
        given()
                .queryParam("sort", "salary,asc")
                .when()
                .get("/employees")
                .then()
                .statusCode(400)
                .body("message", equalTo("Cannot sort by unknown property: salary"));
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
                .body("workEmail", equalTo("ada.lovelace@company.com"))
                .body("contracts", empty());
    }

    @Test
    void getEmployee_returnsContractsFromNewestToOldest() {
        Employee employee = saveEmployee("Ada", "Lovelace", "ada@example.com");
        saveContract(employee, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31));
        saveContract(employee, LocalDate.of(2025, 1, 1), null);
        saveContract(employee, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31));

        given()
                .when()
                .get("/employees/{id}", employee.getId())
                .then()
                .statusCode(200)
                .body("contracts.startDate", contains("2025-01-01", "2024-01-01", "2023-01-01"));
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
                .body("workEmail", equalTo("grace.hopper@company.com"))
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
                .body("workEmail", equalTo("grace.hopper1@company.com"));
    }

    @Test
    void createEmployee_workEmailIsLowercaseWithoutSpecialCharacters() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "firstName", "Seán",
                        "lastName", "O'Brien-Smith",
                        "personalEmail", "sean@example.com"))
                .when()
                .post("/employees")
                .then()
                .statusCode(201)
                .body("workEmail", equalTo("sean.obriensmith@company.com"));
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
