package com.typobank.account.consumers;

import com.typobank.account.dto.AccountEvent;
import com.typobank.account.exception.AccountNotFoundException;
import com.typobank.account.repository.AccountRepository;
import com.typobank.account.repository.InboxBalanceRepository;
import com.typobank.kafka.KafkaMessageHandler;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BonusEventHandler implements KafkaMessageHandler {
    private static final BigDecimal WELCOME_BONUS = BigDecimal.valueOf(1000);

    private final ObjectMapper mapper;
    private final InboxBalanceRepository inboxRepository;
    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public void handle(ConsumerRecord<String, String> record) {
        if (!"AccountCreated".equals(requiredHeader(record, "event-type"))) {
            return;
        }

        if (!"1".equals(requiredHeader(record, "schema-version"))) {
            throw new IllegalArgumentException("Unsupported AccountCreated schema version");
        }

        UUID eventId = UUID.fromString(requiredHeader(record, "event-id"));
        AccountEvent event = mapper.readValue(record.value(), AccountEvent.class);
        if (event == null || event.content() == null || event.content().accountId() <= 0) {
            throw new IllegalArgumentException("AccountCreated requires a positive content.accountId");
        }

        long accountId = event.content().accountId();
        if (inboxRepository.insertBonusIfAbsent(accountId, eventId) == 1
                && accountRepository.incrementBalance(accountId, WELCOME_BONUS) == 0) {
            throw new AccountNotFoundException();
        }
    }

    private static String requiredHeader(ConsumerRecord<String, String> record, String name) {
        var header = record.headers().lastHeader(name);
        if (header == null || header.value() == null || header.value().length == 0) {
            throw new IllegalArgumentException("Missing Kafka header " + name);
        }
        return new String(header.value(), StandardCharsets.UTF_8);
    }
}
