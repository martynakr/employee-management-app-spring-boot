package com.martynakr.employee_creator.contract;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.martynakr.employee_creator.contract.entities.dtos.ContractResponseDto;
import com.martynakr.employee_creator.contract.entities.dtos.CreateContractDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PostMapping
    public ResponseEntity<ContractResponseDto> createContract(@Valid @RequestBody CreateContractDto data) {
        this.contractService.create(data);
        return null;

    }

}
