package com.typobank.account.workers;

import com.typobank.account.publishers.AccountCreateEventPublisher;
import com.typobank.account.repository.OutboxAccountCreateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.InterruptException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.KafkaException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxAccountCreateWorker {

    @Value("${typobank.outbox.batch-size}")
    private int batchSize;

    private final OutboxAccountCreateRepository repository;
    private final AccountCreateEventPublisher publisher;

    @Scheduled(fixedDelayString = "${typobank.outbox.poll-delay}",
            initialDelayString = "${typobank.outbox.poll-delay}")
    @Transactional
    public void publishPendingEvents() {
        for (long accountId : repository.lockPendingAccountIds(batchSize)) {
            try {
                publisher.publish(accountId);
            } catch (InterruptedException | InterruptException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (ExecutionException | TimeoutException | KafkaException | org.apache.kafka.common.KafkaException e) {
                log.warn("Не удалось отправить событие аккаунта {}", accountId, e);
                repository.deferRetry(accountId);
                continue;
            }

            repository.markAsPushed(accountId);
        }
    }
}
