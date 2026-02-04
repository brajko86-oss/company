package org.example.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "company")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String name;

    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "company_contract", joinColumns = @JoinColumn(name = "company_id"), inverseJoinColumns = @JoinColumn (name = "contract_id"))
    private Set<Contract> contracts = new HashSet<>();

    public Company() {
    }

    public void addContract(Contract contract) {
        contracts.add(contract);
        contract.getCompanies().add(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Contract> getContracts() {
        return contracts;
    }

    public void setContracts(Set<Contract> contracts) {
        this.contracts = contracts;
    }
}
