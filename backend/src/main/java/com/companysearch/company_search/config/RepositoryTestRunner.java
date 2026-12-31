package com.companysearch.company_search.config;


//package com.companysearch.config;

import com.companysearch.company_search.repository.CompanyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RepositoryTestRunner implements CommandLineRunner {

    private final CompanyRepository companyRepository;

    public RepositoryTestRunner(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    public void run(String... args) {

        System.out.println("===== REPOSITORY TEST =====");

        System.out.println(
                "Total companies: " +
                        companyRepository.count()
        );

        companyRepository.findAll()
                .stream()
                .limit(5)
                .forEach(company -> {
                    System.out.println(
                            company.getName() + " | " +
                                    company.getCompanyNumber()
                    );
                });

        System.out.println("===========================");
    }
}
