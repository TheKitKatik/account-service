package com.typobank.account.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OutboxAccountCreateRepository {
    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.MANDATORY)
    public void writeToOutbox(long accountId) {
        jdbcTemplate.update("INSERT INTO account_create_outbox (account_id) VALUES (?)", accountId);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public List<Long> lockPendingAccountIds(int limit) {
        return jdbcTemplate.queryForList("""
                SELECT account_id
                FROM account_create_outbox
                WHERE NOT is_pushed AND next_attempt_at <= CURRENT_TIMESTAMP
                ORDER BY next_attempt_at, account_id
                LIMIT ?
                FOR UPDATE SKIP LOCKED
                """, Long.class, limit);
    }

    public void markAsPushed(long accountId) {
        jdbcTemplate.update("""
                UPDATE account_create_outbox
                SET is_pushed = true
                WHERE account_id = ?
                """, accountId);
    }

    public void deferRetry(long accountId) {
        jdbcTemplate.update("""
                UPDATE account_create_outbox
                SET next_attempt_at = statement_timestamp() + INTERVAL '5 seconds'
                WHERE account_id = ?
                """, accountId);
    }
}
