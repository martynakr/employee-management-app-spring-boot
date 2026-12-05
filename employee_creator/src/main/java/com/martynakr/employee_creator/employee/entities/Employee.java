package com.martynakr.employee_creator.employee.entities;

import java.util.ArrayList;
import java.util.List;

import com.martynakr.employee_creator.common.BaseEntity;
import com.martynakr.employee_creator.contract.entities.Contract;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "employees")
public class Employee extends BaseEntity {

    @Column
    private String firstName;

    @Column
    private String lastName;

    @Column(unique = true)
    private String personalEmail;

    @Column(unique = true)
    private String workEmail;

    @OneToMany(mappedBy = "employee")
    private List<Contract> contracts = new ArrayList<>();

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPersonalEmail() {
        return personalEmail;
    }

    public void setPersonalEmail(String personalEmail) {
        this.personalEmail = personalEmail;
    }

    public String getWorkEmail() {
        return workEmail;
    }

    public void setWorkEmail(String workEmail) {
        this.workEmail = workEmail;
    }

    public List<Contract> getContracts() {
        return contracts;
    }

}
