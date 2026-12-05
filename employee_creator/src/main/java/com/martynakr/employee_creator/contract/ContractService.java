package com.martynakr.employee_creator.contract;

import org.springframework.stereotype.Service;

import com.martynakr.employee_creator.contract.entities.dtos.ContractResponseDto;
import com.martynakr.employee_creator.contract.entities.dtos.CreateContractDto;

@Service
public class ContractService {

    private final ContractRepository contractRepository;

    public ContractService(ContractRepository contractRepository) {
        this.contractRepository = contractRepository;
    }

    public ContractResponseDto create(CreateContractDto data) {

        // make sure employee exists
        boolean hasOverlappingContract = false;
        if (data.getEndDate() == null) {
            hasOverlappingContract = this.contractRepository.hasContractActiveFrom(data.getEmployeeId(),
                    data.getStartDate());
        }

        

        return null;
    }
}
