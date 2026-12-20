package com.martynakr.employee_creator.department;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.martynakr.employee_creator.department.dtos.DepartmentDto;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<DepartmentDto> getAll() {
        return this.departmentRepository.findAll(Sort.by("name")).stream()
                .map(DepartmentDto::from)
                .toList();
    }
}
