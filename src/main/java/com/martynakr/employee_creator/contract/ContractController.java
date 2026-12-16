package com.martynakr.employee_creator.contract;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.martynakr.employee_creator.contract.entities.dtos.ContractSummaryDto;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/contracts")
@Tag(name = "contracts", description = "Contracts endpoint")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<ContractSummaryDto>> getAllContracts(
            @PageableDefault(size = 10, sort = { "startDate", "id" }, direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(this.contractService.getAll(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContractSummaryDto> getContract(@PathVariable Long id) {
        return ResponseEntity.ok(this.contractService.getById(id));
    }

}
