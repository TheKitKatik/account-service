package com.typobank.account.repository;

import com.typobank.account.entity.InboxBalanceEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface InboxBalanceRepository extends JpaRepository<InboxBalanceEvent, Long> {

    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO inbox_balance_event (account_id, event_id)
            VALUES (:accountId, :eventId)
            ON CONFLICT (account_id) DO NOTHING
            """)
    int insertBonusIfAbsent(@Param("accountId") long accountId, @Param("eventId") UUID eventId);
}
