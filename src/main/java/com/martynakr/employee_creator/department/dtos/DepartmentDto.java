package com.martynakr.employee_creator.department.dtos;

import com.martynakr.employee_creator.department.entities.Department;

public record DepartmentDto(Long id, String name) {

    public static DepartmentDto from(Department department) {
        return new DepartmentDto(department.getId(), department.getName());
    }
}
