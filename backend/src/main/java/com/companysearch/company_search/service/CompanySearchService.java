
package com.companysearch.company_search.service;

import com.companysearch.company_search.dto.CompanyResponse;
import com.companysearch.company_search.dto.CompanyFilterOptions;
import com.companysearch.company_search.entity.Company;
import com.companysearch.company_search.repository.CompanyRepository;
import com.companysearch.company_search.repository.CompanySearchRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class CompanySearchService {

    private final CompanySearchRepository companySearchRepository;
    private final CompanyRepository companyRepository;

    public CompanySearchService(
            CompanySearchRepository companySearchRepository,
            CompanyRepository companyRepository) {

        this.companySearchRepository = companySearchRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional(readOnly = true)
    public Page<CompanyResponse> searchCompanies(
            String query,
            String state,
            String status,
            int page,
            int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        String normalizedQuery =
                query == null || query.isBlank()
                        ? null
                        : query.trim();

        String normalizedState =
                state == null || state.isBlank()
                        ? null
                        : state.trim();

        String normalizedStatus =
                status == null || status.isBlank()
                        ? null
                        : status.trim();

        Pageable pageable = PageRequest.of(page, size);

        Page<Company> companies =
                companySearchRepository.searchCompanies(
                        normalizedQuery,
                        normalizedState,
                        normalizedStatus,
                        pageable
                );

        return companies.map(
                company -> convertToDTO(company, normalizedQuery)
        );
    }

    private CompanyResponse convertToDTO(
            Company company,
            String query) {

        List<String> oldNames = company.getAliases()
                .stream()
                .map(alias -> alias.getOldName())
                .toList();

        String matchType = determineMatchType(
                company,
                oldNames,
                query
        );

        String matchExplanation =
                getMatchExplanation(matchType);

        return new CompanyResponse(
                company.getId(),
                company.getCompanyNumber(),
                company.getName(),
                company.getState(),
                company.getIncorporated(),
                company.getStatus(),
                company.getPaidUpCapitalInr(),
                oldNames,
                matchType,
                matchExplanation
        );
    }

    private String determineMatchType(
            Company company,
            List<String> oldNames,
            String query) {

        if (query == null || query.isBlank()) {
            return null;
        }

        String normalizedQuery = normalize(query);

        String companyNumber = normalize(
                company.getCompanyNumber()
        );

        String currentName = normalize(
                company.getName()
        );

        if (companyNumber.equals(normalizedQuery)) {
            return "COMPANY_NUMBER";
        }

        if (currentName.equals(normalizedQuery)) {
            return "CURRENT_NAME";
        }

        boolean exactFormerName = oldNames.stream()
                .anyMatch(oldName ->
                        normalize(oldName).equals(normalizedQuery)
                );

        if (exactFormerName) {
            return "FORMER_NAME";
        }

        if (currentName.contains(normalizedQuery)) {
            return "PARTIAL_NAME";
        }

        boolean partialFormerName = oldNames.stream()
                .anyMatch(oldName ->
                        normalize(oldName).contains(normalizedQuery)
                );

        if (partialFormerName) {
            return "PARTIAL_FORMER_NAME";
        }

        return "FUZZY_NAME";
    }

    private String getMatchExplanation(String matchType) {

        if (matchType == null) {
            return null;
        }

        return switch (matchType) {

            case "COMPANY_NUMBER" ->
                    "Exact company registration number match.";

            case "CURRENT_NAME" ->
                    "Exact match with the registered company name.";

            case "FORMER_NAME" ->
                    "Matched using the company's former registered name.";

            case "PARTIAL_NAME" ->
                    "Your search appears within the current company name.";

            case "PARTIAL_FORMER_NAME" ->
                    "Your search appears within a former company name.";

            case "FUZZY_NAME" ->
                    "Similar spelling to your search. Some words may contain spelling differences.";

            default ->
                    "Company matched your search criteria.";
        };
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

    public CompanyFilterOptions getFilterOptions() {
        return new CompanyFilterOptions(
                companyRepository.findDistinctStates(),
                companyRepository.findDistinctStatuses()
        );
    }
}
