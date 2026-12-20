package com.martynakr.employee_creator.contract;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.martynakr.employee_creator.BaseIntegrationTest;
import com.martynakr.employee_creator.employee.entities.Employee;

import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;

class EmployeeContractsTest extends BaseIntegrationTest {

    private Employee employee;

    @BeforeEach
    void createEmployee() {
        employee = saveEmployee("Ada", "Lovelace", "ada@example.com");
    }

    private Map<String, Object> contract(String startDate, String endDate) {
        Map<String, Object> body = new HashMap<>();
        body.put("departmentId", defaultDepartment().getId());
        body.put("role", "Software Engineer");
        body.put("startDate", startDate);
        body.put("endDate", endDate);
        body.put("contractType", endDate == null ? "PERMANENT" : "CONTRACT");
        body.put("employmentBasis", "FULL_TIME");
        body.put("hoursPerWeek", 38);
        body.put("salary", 85000);
        return body;
    }

    private ValidatableResponse postContract(Object employeeId, Map<String, Object> body) {
        return given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/employees/{id}/contracts", employeeId)
                .then();
    }

    @Test
    void createContract_returns201WithContract() {
        postContract(employee.getId(), contract("2027-01-01", "2027-12-31"))
                .statusCode(201)
                .body("id", notNullValue())
                .body("department.id", equalTo(defaultDepartment().getId().intValue()))
                .body("role", equalTo("Software Engineer"))
                .body("startDate", equalTo("2027-01-01"))
                .body("endDate", equalTo("2027-12-31"))
                .body("contractType", equalTo("CONTRACT"))
                .body("employmentBasis", equalTo("FULL_TIME"))
                .body("hoursPerWeek", equalTo(38))
                .body("salary", equalTo(85000));

        assertThat(contractRepository.count()).isEqualTo(1);
    }

    @Test
    void createContract_withoutEndDate_returns201() {
        postContract(employee.getId(), contract("2027-01-01", null))
                .statusCode(201)
                .body("endDate", nullValue());
    }

    @Test
    void createdContract_appearsOnEmployeeDetails() {
        postContract(employee.getId(), contract("2027-01-01", null)).statusCode(201);

        given()
                .when()
                .get("/employees/{id}", employee.getId())
                .then()
                .statusCode(200)
                .body("contracts", hasSize(1))
                .body("contracts[0].startDate", equalTo("2027-01-01"))
                .body("contracts[0]", not(hasKey("employee")));
    }

    @Test
    void contract_expiringSoon_isTrueOnlyWhenEndDateIsWithin30Days() {
        LocalDate today = LocalDate.now();

        postContract(employee.getId(), contract(today.minusDays(400).toString(), today.minusDays(1).toString()))
                .statusCode(201)
                .body("expiringSoon", equalTo(false));

        postContract(employee.getId(), contract(today.toString(), today.plusDays(30).toString()))
                .statusCode(201)
                .body("expiringSoon", equalTo(true));

        postContract(employee.getId(), contract(today.plusDays(31).toString(), today.plusDays(60).toString()))
                .statusCode(201)
                .body("expiringSoon", equalTo(false));

        postContract(employee.getId(), contract(today.plusDays(61).toString(), null))
                .statusCode(201)
                .body("expiringSoon", equalTo(false));
    }

    @Test
    void contract_active_isTrueOnlyWhenTodayIsWithinContractDates() {
        LocalDate today = LocalDate.now();

        postContract(employee.getId(), contract(today.minusDays(400).toString(), today.minusDays(1).toString()))
                .statusCode(201)
                .body("active", equalTo(false));

        postContract(employee.getId(), contract(today.toString(), today.plusDays(30).toString()))
                .statusCode(201)
                .body("active", equalTo(true));

        postContract(employee.getId(), contract(today.plusDays(31).toString(), null))
                .statusCode(201)
                .body("active", equalTo(false));
    }

    @Test
    void createContract_forMissingEmployee_returns404() {
        postContract(999999, contract("2027-01-01", null))
                .statusCode(404)
                .body("message", equalTo("Employee with id: 999999 not found"));

        assertThat(contractRepository.count()).isZero();
    }

    @Test
    void createContract_overlappingExistingContract_returns409() {
        postContract(employee.getId(), contract("2027-01-01", "2027-12-31")).statusCode(201);

        postContract(employee.getId(), contract("2027-06-01", "2028-06-01"))
                .statusCode(409)
                .body("status", equalTo(409));

        assertThat(contractRepository.count()).isEqualTo(1);
    }

    @Test
    void createContract_afterOpenEndedContract_returns409() {
        postContract(employee.getId(), contract("2027-01-01", null)).statusCode(201);

        postContract(employee.getId(), contract("2030-01-01", "2030-12-31"))
                .statusCode(409);
    }

    @Test
    void createContract_openEndedBeforeExistingContract_returns409() {
        postContract(employee.getId(), contract("2028-01-01", "2028-12-31")).statusCode(201);

        postContract(employee.getId(), contract("2027-01-01", null))
                .statusCode(409);
    }

    @Test
    void createContract_afterPreviousContractEnded_returns201() {
        postContract(employee.getId(), contract("2027-01-01", "2027-12-31")).statusCode(201);

        postContract(employee.getId(), contract("2028-01-01", null))
                .statusCode(201);

        assertThat(contractRepository.count()).isEqualTo(2);
    }

    @Test
    void createContract_overlappingAnotherEmployeesContract_returns201() {
        Employee other = saveEmployee("Alan", "Turing", "alan@example.com");
        postContract(other.getId(), contract("2027-01-01", null)).statusCode(201);

        postContract(employee.getId(), contract("2027-01-01", null))
                .statusCode(201);
    }

    @Test
    void createContract_withEndDateBeforeStartDate_returns400() {
        postContract(employee.getId(), contract("2027-12-31", "2027-01-01"))
                .statusCode(400)
                .body("details", hasKey("startDate"));
    }

    @Test
    void createContract_permanentWithEndDate_returns400() {
        Map<String, Object> body = contract("2027-01-01", "2027-12-31");
        body.put("contractType", "PERMANENT");

        postContract(employee.getId(), body)
                .statusCode(400)
                .body("message", equalTo("Permanent contracts can't have an end date"));

        assertThat(contractRepository.count()).isZero();
    }

    @Test
    void createContract_fixedTermWithoutEndDate_returns400() {
        Map<String, Object> body = contract("2027-01-01", null);
        body.put("contractType", "CONTRACT");

        postContract(employee.getId(), body)
                .statusCode(400)
                .body("message", equalTo("Fixed-term contracts must have an end date"));

        assertThat(contractRepository.count()).isZero();
    }

    @Test
    void createContract_withoutStartDate_returns400() {
        postContract(employee.getId(), contract(null, null))
                .statusCode(400)
                .body("details", hasKey("startDate"));
    }

    @Test
    void createContract_withInvalidEnums_returns400() {
        Map<String, Object> body = contract("2027-01-01", null);
        body.put("contractType", "FREELANCE");
        body.put("employmentBasis", null);

        postContract(employee.getId(), body)
                .statusCode(400)
                .body("details", hasKey("contractType"))
                .body("details", hasKey("employmentBasis"));
    }

    @Test
    void createContract_withInvalidHoursAndSalary_returns400() {
        Map<String, Object> body = contract("2027-01-01", null);
        body.put("hoursPerWeek", 0);
        body.put("salary", 10);

        postContract(employee.getId(), body)
                .statusCode(400)
                .body("details", hasKey("hoursPerWeek"))
                .body("details", hasKey("salary"));

        assertThat(contractRepository.count()).isZero();
    }
}
