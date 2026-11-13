package com.nexora.bank.customer_service.batch.reader;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Iterator;
import java.util.List;

@RequiredArgsConstructor
public class InvestorIndexReader implements ItemReader<Long> {

    private final JdbcTemplate jdbcTemplate;

    private static final int PAGE_SIZE = 500;

    private long lastId = 0L;
    private Iterator<Long> currentPage = List.<Long>of().iterator();
    private boolean finished = false;

    @Override
    public Long read() {
        if (finished) {
            return null;
        }

        if (!currentPage.hasNext()) {
            List<Long> ids = jdbcTemplate.queryForList(
                    """
                    SELECT TOP (500) id
                    FROM investor
                    WHERE id > ?
                    ORDER BY id ASC
                    """,
                    Long.class,
                    lastId
            );

            if (ids.isEmpty()) {
                finished = true;
                return null;
            }

            currentPage = ids.iterator();
        }

        Long id = currentPage.next();
        lastId = id;

        return id;
    }
}