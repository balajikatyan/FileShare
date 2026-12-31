
package com.companysearch.company_search.controller;

import com.companysearch.company_search.dto.CompanyResponse;
import com.companysearch.company_search.repository.CompanyRepository;
import com.companysearch.company_search.service.CompanySearchService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import com.companysearch.company_search.dto.CompanyFilterOptions;
import org.springframework.web.bind.annotation.GetMapping;

//@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "http://localhost:3000")
public class CompanySearchController {

    private final CompanySearchService searchService;

    public CompanySearchController(
            CompanySearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public Page<CompanyResponse> searchCompanies(

            @RequestParam(required = false) String q,

            @RequestParam(required = false) String state,

            @RequestParam(required = false) String status,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        return searchService.searchCompanies(
                q, state, status, page, size
        );
    }


    @GetMapping("/filters")
    public CompanyFilterOptions getFilterOptions() {
        return searchService.getFilterOptions();
    }

}
