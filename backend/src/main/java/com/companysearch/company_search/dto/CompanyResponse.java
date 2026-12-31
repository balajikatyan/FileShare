
package com.companysearch.company_search.dto;

import java.time.LocalDate;
import java.util.List;

public record CompanyResponse(
        Long id,
        String companyNumber,
        String name,
        String state,
        LocalDate incorporated,
        String status,
        Long paidUpCapitalInr,
        List<String> oldNames,
        String matchType,
        String matchExplanation
) {}
