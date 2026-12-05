package com.martynakr.employee_creator.employee;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.martynakr.employee_creator.employee.entities.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByPersonalEmail(String email);

    boolean existsByWorkEmail(String email);

    @Query("""
            SELECT e
            FROM Employee e
            LEFT JOIN FETCH e.contracts
            WHERE e.id=:id
            """)
    Optional<Employee> findByIdWithContracts(Long id);

}
