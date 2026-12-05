package com.martynakr.employee_creator.contract;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.martynakr.employee_creator.contract.entities.Contract;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    // for new contracts with an end date
    @Query("""
            SELECT COUNT(c) > 0
            FROM Contract c
            WHERE c.employee.id = :employeeId
            AND c.startDate <= :newEndDate
            AND (c.endDate IS NULL OR c.endDate >= :newStartDate)
                """)
    boolean hasOverlappingContract(Long employeeId, LocalDate newStartDate, LocalDate newEndDate);

    // for new contracts with end date null
    @Query("""
            SELECT COUNT(c) > 0
            FROM Contract c
            WHERE c.employee.id = :employeeId
            AND (c.endDate IS NULL OR c.endDate >= :newStartDate)
                """)
    boolean hasContractActiveFrom(Long employeeId, LocalDate newStartDate);

}
