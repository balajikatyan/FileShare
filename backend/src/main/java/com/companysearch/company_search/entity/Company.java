package com.companysearch.company_search.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_number", nullable = false, unique = true)
    private String companyNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String state;

    private LocalDate incorporated;

    private String status;

    @Column(name = "paid_up_capital_inr")
    private Long paidUpCapitalInr;

    @OneToMany(
            mappedBy = "company",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CompanyAlias> aliases = new ArrayList<>();

    public Company() {
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyNumber() {
        return companyNumber;
    }

    public void setCompanyNumber(String companyNumber) {
        this.companyNumber = companyNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public LocalDate getIncorporated() {
        return incorporated;
    }

    public void setIncorporated(LocalDate incorporated) {
        this.incorporated = incorporated;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getPaidUpCapitalInr() {
        return paidUpCapitalInr;
    }

    public void setPaidUpCapitalInr(Long paidUpCapitalInr) {
        this.paidUpCapitalInr = paidUpCapitalInr;
    }

    public List<CompanyAlias> getAliases() {
        return aliases;
    }

    public void setAliases(List<CompanyAlias> aliases) {
        this.aliases = aliases;
    }
}