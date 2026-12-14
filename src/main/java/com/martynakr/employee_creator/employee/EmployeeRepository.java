package com.martynakr.employee_creator.employee;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.martynakr.employee_creator.employee.entities.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByPersonalEmail(String email);

    boolean existsByWorkEmail(String email);

    Page<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName,
            String lastName, Pageable pageable);

    @Query("""
            SELECT e
            FROM Employee e
            LEFT JOIN FETCH e.contracts c
            LEFT JOIN FETCH c.department
            WHERE e.id=:id
            ORDER BY c.startDate DESC
            """)
    Optional<Employee> findByIdWithContracts(Long id);

}
