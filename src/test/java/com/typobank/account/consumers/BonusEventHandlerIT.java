package com.typobank.account.consumers;

import com.typobank.account.config.ContainersConfig;
import com.typobank.account.entity.Account;
import com.typobank.account.entity.AccountStatus;
import com.typobank.account.exception.AccountNotFoundException;
import com.typobank.account.repository.AccountRepository;
import com.typobank.account.repository.InboxBalanceRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "typobank.kafka.subscriptions.enabled=false")
@Import(ContainersConfig.class)
@ActiveProfiles("test")
class BonusEventHandlerIT {

    @Autowired
    private BonusEventHandler handler;

    @Autowired
    private AccountRepository accounts;

    @Autowired
    private InboxBalanceRepository inbox;

    @Test
    void appliesOneBonusEvenWhenAccountCreatedEventsHaveDifferentIds() {
        Account account = accounts.save(new Account("Bonus test", new BigDecimal("125.50"), AccountStatus.MUGGLES));
        long accountId = account.getId();

        handler.handle(accountCreated(accountId, UUID.randomUUID()));
        handler.handle(accountCreated(accountId, UUID.randomUUID()));

        assertThat(accounts.findById(accountId).orElseThrow().getBalance()).isEqualByComparingTo("1125.50");
        assertThat(inbox.existsById(accountId)).isTrue();
    }

    @Test
    void rollsBackInboxInsertWhenAccountDoesNotExist() {
        long missingAccountId = Long.MAX_VALUE;

        assertThatThrownBy(() -> handler.handle(accountCreated(missingAccountId, UUID.randomUUID())))
                .isInstanceOf(AccountNotFoundException.class);

        assertThat(inbox.existsById(missingAccountId)).isFalse();
    }

    private static ConsumerRecord<String, String> accountCreated(long accountId, UUID eventId) {
        var record = new ConsumerRecord<>(
                "accounts.events.v1", 0, 0, Long.toString(accountId),
                """
                {"content":{"accountId":%d}}
                """.formatted(accountId));
        record.headers().add("event-type", "AccountCreated".getBytes(StandardCharsets.UTF_8));
        record.headers().add("schema-version", "1".getBytes(StandardCharsets.UTF_8));
        record.headers().add("event-id", eventId.toString().getBytes(StandardCharsets.UTF_8));
        return record;
    }
}
