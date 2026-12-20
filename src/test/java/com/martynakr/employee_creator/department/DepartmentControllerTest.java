package com.martynakr.employee_creator.department;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import com.martynakr.employee_creator.BaseIntegrationTest;

class DepartmentControllerTest extends BaseIntegrationTest {

    @Test
    void getAllDepartments_returnsDepartmentsSortedByName() {
        given()
                .when()
                .get("/departments")
                .then()
                .statusCode(200)
                .body("id", everyItem(notNullValue()))
                .body("name", contains("Customer Support", "Engineering", "Finance", "Human Resources", "IT",
                        "Legal", "Marketing", "Operations", "Product", "Sales"));
    }
}
