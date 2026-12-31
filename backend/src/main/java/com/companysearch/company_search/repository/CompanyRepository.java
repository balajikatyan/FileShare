package com.companysearch.company_search.repository;

import com.companysearch.company_search.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;

// Add these methods inside your existing CompanyRepository interf

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository
        extends JpaRepository<Company, Long> {

    Optional<Company> findByCompanyNumber(String companyNumber);


    @Query("SELECT DISTINCT c.state FROM Company c " +
            "WHERE c.state IS NOT NULL AND TRIM(c.state) <> '' " +
            "ORDER BY c.state")
     List<String> findDistinctStates();

    @Query("SELECT DISTINCT c.status FROM Company c " +
            "WHERE c.status IS NOT NULL AND TRIM(c.status) <> '' " +
            "ORDER BY c.status")
     List<String> findDistinctStatuses();

}