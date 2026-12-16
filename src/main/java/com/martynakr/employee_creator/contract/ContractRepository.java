package com.martynakr.employee_creator.contract;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.martynakr.employee_creator.contract.entities.Contract;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    @Override
    @EntityGraph(attributePaths = { "employee", "department" })
    Page<Contract> findAll(Pageable pageable);

    @EntityGraph(attributePaths = { "employee", "department" })
    Optional<Contract> findWithEmployeeAndDepartmentById(Long id);

    @Query("""
            SELECT COUNT(c) > 0
            FROM Contract c
            WHERE c.employee.id = :employeeId
            AND (:newEndDate IS NULL OR c.startDate <= :newEndDate)
            AND (c.endDate IS NULL OR c.endDate >= :newStartDate)
            """)
    boolean hasOverlappingContract(Long employeeId, LocalDate newStartDate, LocalDate newEndDate);
}
