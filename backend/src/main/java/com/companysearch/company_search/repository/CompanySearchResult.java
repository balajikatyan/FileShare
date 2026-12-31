
package com.companysearch.company_search.repository;

import java.time.LocalDate;

public interface CompanySearchResult {

    Long getId();

    String getCompanyNumber();

    String getName();

    String getState();

    LocalDate getIncorporated();

    String getStatus();

    Long getPaidUpCapitalInr();

    String getMatchType();

    Double getRelevanceScore();
}
