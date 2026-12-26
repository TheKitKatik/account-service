package com.typobank.account.publishers;

import com.typobank.account.dto.AccountEvent;
import com.typobank.kafka.TypobankEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class AccountCreateEventPublisher {
    private final TypobankEventPublisher publisher;

    @Value("${typobank.outbox.send-timeout-ms}")
    private long sendTimeoutMillis;

    public void publish(long accountId) throws ExecutionException, InterruptedException, TimeoutException {
        publisher.publish(
                "accounts.events.v1",
                Long.toString(accountId),
                "AccountCreated",
                1,
                null,
                new AccountEvent.Content(accountId)
        ).get(sendTimeoutMillis, TimeUnit.MILLISECONDS);
    }
}
