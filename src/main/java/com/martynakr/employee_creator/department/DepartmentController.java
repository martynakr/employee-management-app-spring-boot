package com.martynakr.employee_creator.department;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.martynakr.employee_creator.department.dtos.DepartmentDto;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/departments")
@Tag(name = "departments", description = "Departments endpoint")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ResponseEntity<List<DepartmentDto>> getAllDepartments() {
        return ResponseEntity.ok(this.departmentService.getAll());
    }

}
