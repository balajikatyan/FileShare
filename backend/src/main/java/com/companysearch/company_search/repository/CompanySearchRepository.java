
package com.companysearch.company_search.repository;

import com.companysearch.company_search.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompanySearchRepository
        extends JpaRepository<Company, Long> {

    @Query(
            value = """
            WITH filtered AS (
                SELECT c.*
                FROM companies c
                WHERE
                    (
                        CAST(:state AS text) IS NULL
                        OR LOWER(c.state) = LOWER(CAST(:state AS text))
                    )
                    AND
                    (
                        CAST(:status AS text) IS NULL
                        OR LOWER(c.status) = LOWER(CAST(:status AS text))
                    )
            ),

            query_tokens AS (
                SELECT DISTINCT token
                FROM regexp_split_to_table(
                    LOWER(TRIM(COALESCE(CAST(:query AS text), ''))),
                    '[^[:alnum:]]+'
                ) AS token
                WHERE token <> ''
            ),

            strong_matches AS (
                SELECT f.id
                FROM filtered f
                WHERE
                    CAST(:query AS text) IS NOT NULL
                    AND TRIM(CAST(:query AS text)) <> ''
                    AND (
                        LOWER(f.company_number) =
                            LOWER(TRIM(CAST(:query AS text)))

                        OR LOWER(f.name) =
                            LOWER(TRIM(CAST(:query AS text)))

                        OR f.name ILIKE
                            '%' || TRIM(CAST(:query AS text)) || '%'

                        OR EXISTS (
                            SELECT 1
                            FROM company_aliases a
                            WHERE a.company_id = f.id
                            AND (
                                LOWER(a.old_name) =
                                    LOWER(TRIM(CAST(:query AS text)))

                                OR a.old_name ILIKE
                                    '%' || TRIM(CAST(:query AS text)) || '%'
                            )
                        )
                    )
            ),

            token_scores AS (
                SELECT
                    f.id,
                    qt.token,

                    GREATEST(
                        word_similarity(
                            qt.token,
                            LOWER(f.name)
                        ),

                        COALESCE(
                            (
                                SELECT MAX(
                                    word_similarity(
                                        qt.token,
                                        LOWER(a.old_name)
                                    )
                                )
                                FROM company_aliases a
                                WHERE a.company_id = f.id
                            ),
                            0
                        )
                    ) AS token_score

                FROM filtered f
                CROSS JOIN query_tokens qt
            ),

            fuzzy_matches AS (
                SELECT
                    ts.id,
                    AVG(ts.token_score) AS relevance_score

                FROM token_scores ts

                GROUP BY ts.id

                HAVING
                    COUNT(*) FILTER (
                        WHERE ts.token_score >= 0.40
                    ) = (
                        SELECT COUNT(*)
                        FROM query_tokens
                    )
            )

            SELECT f.*
            FROM filtered f

            LEFT JOIN fuzzy_matches fm
                ON fm.id = f.id

            WHERE
                CAST(:query AS text) IS NULL
                OR TRIM(CAST(:query AS text)) = ''

                OR EXISTS (
                    SELECT 1
                    FROM strong_matches sm
                    WHERE sm.id = f.id
                )

                OR (
                    NOT EXISTS (
                        SELECT 1
                        FROM strong_matches
                    )
                    AND fm.id IS NOT NULL
                )

            ORDER BY

                CASE
                    WHEN CAST(:query AS text) IS NULL
                         OR TRIM(CAST(:query AS text)) = ''
                        THEN 5

                    WHEN LOWER(f.company_number) =
                         LOWER(TRIM(CAST(:query AS text)))
                        THEN 1

                    WHEN LOWER(f.name) =
                         LOWER(TRIM(CAST(:query AS text)))
                        THEN 2

                    WHEN EXISTS (
                        SELECT 1
                        FROM company_aliases a
                        WHERE a.company_id = f.id
                        AND LOWER(a.old_name) =
                            LOWER(TRIM(CAST(:query AS text)))
                    )
                        THEN 3

                    WHEN f.name ILIKE
                         '%' || TRIM(CAST(:query AS text)) || '%'
                        THEN 4

                    WHEN EXISTS (
                        SELECT 1
                        FROM company_aliases a
                        WHERE a.company_id = f.id
                        AND a.old_name ILIKE
                            '%' || TRIM(CAST(:query AS text)) || '%'
                    )
                        THEN 5

                    ELSE 6
                END,

                COALESCE(fm.relevance_score, 0) DESC,

                f.name ASC,
                f.id ASC
            """,

            countQuery = """
            WITH filtered AS (
                SELECT c.*
                FROM companies c
                WHERE
                    (
                        CAST(:state AS text) IS NULL
                        OR LOWER(c.state) = LOWER(CAST(:state AS text))
                    )
                    AND
                    (
                        CAST(:status AS text) IS NULL
                        OR LOWER(c.status) = LOWER(CAST(:status AS text))
                    )
            ),

            query_tokens AS (
                SELECT DISTINCT token
                FROM regexp_split_to_table(
                    LOWER(TRIM(COALESCE(CAST(:query AS text), ''))),
                    '[^[:alnum:]]+'
                ) AS token
                WHERE token <> ''
            ),

            strong_matches AS (
                SELECT f.id
                FROM filtered f
                WHERE
                    CAST(:query AS text) IS NOT NULL
                    AND TRIM(CAST(:query AS text)) <> ''
                    AND (
                        LOWER(f.company_number) =
                            LOWER(TRIM(CAST(:query AS text)))

                        OR LOWER(f.name) =
                            LOWER(TRIM(CAST(:query AS text)))

                        OR f.name ILIKE
                            '%' || TRIM(CAST(:query AS text)) || '%'

                        OR EXISTS (
                            SELECT 1
                            FROM company_aliases a
                            WHERE a.company_id = f.id
                            AND (
                                LOWER(a.old_name) =
                                    LOWER(TRIM(CAST(:query AS text)))

                                OR a.old_name ILIKE
                                    '%' || TRIM(CAST(:query AS text)) || '%'
                            )
                        )
                    )
            ),

            token_scores AS (
                SELECT
                    f.id,
                    qt.token,

                    GREATEST(
                        word_similarity(
                            qt.token,
                            LOWER(f.name)
                        ),

                        COALESCE(
                            (
                                SELECT MAX(
                                    word_similarity(
                                        qt.token,
                                        LOWER(a.old_name)
                                    )
                                )
                                FROM company_aliases a
                                WHERE a.company_id = f.id
                            ),
                            0
                        )
                    ) AS token_score

                FROM filtered f
                CROSS JOIN query_tokens qt
            ),

            fuzzy_matches AS (
                SELECT ts.id
                FROM token_scores ts
                GROUP BY ts.id
                HAVING
                    COUNT(*) FILTER (
                        WHERE ts.token_score >= 0.40
                    ) = (
                        SELECT COUNT(*)
                        FROM query_tokens
                    )
            )

            SELECT COUNT(*)
            FROM filtered f

            WHERE
                CAST(:query AS text) IS NULL
                OR TRIM(CAST(:query AS text)) = ''

                OR EXISTS (
                    SELECT 1
                    FROM strong_matches sm
                    WHERE sm.id = f.id
                )

                OR (
                    NOT EXISTS (
                        SELECT 1
                        FROM strong_matches
                    )
                    AND EXISTS (
                        SELECT 1
                        FROM fuzzy_matches fm
                        WHERE fm.id = f.id
                    )
                )
            """,

            nativeQuery = true
    )
    Page<Company> searchCompanies(
            @Param("query") String query,
            @Param("state") String state,
            @Param("status") String status,
            Pageable pageable
    );
}
