package com.companysearch.company_search.repository;

import com.companysearch.company_search.entity.CompanyAlias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyAliasRepository
        extends JpaRepository<CompanyAlias, Long> {

    List<CompanyAlias> findByOldNameContainingIgnoreCase(
            String oldName
    );

}