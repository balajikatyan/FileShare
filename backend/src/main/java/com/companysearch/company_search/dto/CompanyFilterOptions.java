package com.companysearch.company_search.dto;

import java.util.List;

public record CompanyFilterOptions(
        List<String> states,
        List<String> statuses
) {}
