package com.nexora.bank.customer_service.search;

import com.nexora.bank.customer_service.document.InvestorDocument;
import com.nexora.bank.customer_service.repository.elasticsearch.InvestorSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InvestorIndexService {

    private final NamedParameterJdbcTemplate jdbc;
    private final InvestorSearchRepository searchRepository;

    public InvestorIndexRow loadRow(Long investorId) {
        String sql = """
            SELECT
                i.id,
                i.given_name,
                i.surname,
                i.status,
                i.dob,
                i.email,
                a.post_code
            FROM investor i
            LEFT JOIN investor_address a
                ON a.investor_id = i.id
            WHERE i.id = :investorId
            """;

        List<InvestorIndexRow> rows = jdbc.query(
                sql,
                Map.of("investorId", investorId),
                (rs, rowNum) -> {
                    Long id = rs.getLong("id");

                    return new InvestorIndexRow(
                            id,
                            rs.getString("given_name"),
                            rs.getString("surname"),
                            rs.getString("status"),
                            rs.getDate("dob").toLocalDate(),
                            rs.getString("email"),
                            rs.getString("post_code"),
                            loadAccountIds(id),
                            hasActiveAccount(id)
                    );
                }
        );

        return rows.isEmpty() ? null : rows.get(0);
    }

    private List<Long> loadAccountIds(Long investorId) {
        return jdbc.queryForList(
                """
                SELECT id
                FROM investor_account
                WHERE investor_id = :investorId
                """,
                Map.of("investorId", investorId),
                Long.class
        );
    }

    private boolean hasActiveAccount(Long investorId) {
        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM investor_account
                WHERE investor_id = :investorId
                  AND status = 'ACTIVE'
                """,
                Map.of("investorId", investorId),
                Integer.class
        );

        return count != null && count > 0;
    }

    public InvestorDocument toDocument(InvestorIndexRow row) {
        InvestorDocument document = new InvestorDocument();

        document.setInvestorId(row.investorId());
        document.setFullName(
                row.givenName() + " " + row.surname()
        );
        document.setStatus(row.status());
        document.setDateOfBirth(row.dateOfBirth());
        document.setEmail(row.email());
        document.setPostCode(row.postCode());
        document.setAccountIds(row.accountIds());
        document.setHasActiveAccount(row.hasActiveAccount());

        return document;
    }

    public void reindexInvestor(Long investorId) {
        InvestorIndexRow row = loadRow(investorId);

        if (row == null) {
            searchRepository.deleteById(investorId);
            return;
        }

        searchRepository.save(toDocument(row));
    }

    public void indexAll(List<InvestorIndexRow> rows) {
        List<InvestorDocument> documents = new ArrayList<>();

        for (InvestorIndexRow row : rows) {
            documents.add(toDocument(row));
        }

        searchRepository.saveAll(documents);
    }
}