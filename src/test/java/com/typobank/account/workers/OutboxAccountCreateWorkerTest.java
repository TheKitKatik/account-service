package com.typobank.account.workers;

import com.typobank.account.dto.AccountEvent;
import com.typobank.account.publishers.AccountCreateEventPublisher;
import com.typobank.account.repository.OutboxAccountCreateRepository;
import com.typobank.kafka.TypobankEventPublisher;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

class OutboxAccountCreateWorkerTest {

    @Test
    void defersFailedSendAndPublishesTheNextAccountCreatedEvent() {
        TestOutboxRepository repository = new TestOutboxRepository();
        List<ProducerRecord<String, String>> records = new ArrayList<>();
        KafkaTemplate<String, String> kafka = new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(Map.of())) {
            @Override
            public CompletableFuture<SendResult<String, String>> send(ProducerRecord<String, String> record) {
                records.add(record);
                if (record.key().equals("1")) {
                    return CompletableFuture.failedFuture(new IllegalStateException("Send failed"));
                }
                return CompletableFuture.completedFuture(new SendResult<>(record, null));
            }
        };
        JsonMapper mapper = JsonMapper.builder().build();
        AccountCreateEventPublisher publisher = new AccountCreateEventPublisher(new TypobankEventPublisher(kafka, mapper));
        ReflectionTestUtils.setField(publisher, "sendTimeoutMillis", 5000L);
        OutboxAccountCreateWorker worker = new OutboxAccountCreateWorker(repository, publisher);
        ReflectionTestUtils.setField(worker, "batchSize", 2);

        worker.publishPendingEvents();

        assertThat(repository.deferred).containsExactly(1L);
        assertThat(repository.pushed).containsExactly(2L);
        assertThat(records).extracting(ProducerRecord::key).containsExactly("1", "2");
        ProducerRecord<String, String> record = records.get(1);
        assertThat(record.topic()).isEqualTo("accounts.events.v1");
        assertThat(new String(record.headers().lastHeader("event-type").value(), StandardCharsets.UTF_8))
                .isEqualTo("AccountCreated");
        assertThat(mapper.readValue(record.value(), AccountEvent.class).content().accountId()).isEqualTo(2L);
    }

    private static class TestOutboxRepository extends OutboxAccountCreateRepository {
        private final List<Long> deferred = new ArrayList<>();
        private final List<Long> pushed = new ArrayList<>();

        TestOutboxRepository() {
            super(new JdbcTemplate());
        }

        @Override
        public List<Long> lockPendingAccountIds(int limit) {
            return List.of(1L, 2L);
        }

        @Override
        public void deferRetry(long accountId) {
            deferred.add(accountId);
        }

        @Override
        public void markAsPushed(long accountId) {
            pushed.add(accountId);
        }
    }
}
