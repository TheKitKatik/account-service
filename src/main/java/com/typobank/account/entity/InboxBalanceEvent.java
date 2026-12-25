package com.typobank.account.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;
import java.util.UUID;

@Entity
public class InboxBalanceEvent {

    @Id
    private Long accountId;
    private UUID eventId;
    private Instant createdAt;
}
