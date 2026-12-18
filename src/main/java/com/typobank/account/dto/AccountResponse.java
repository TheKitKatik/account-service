package com.typobank.account.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.typobank.account.entity.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        String fio,
        BigDecimal balance,
        AccountStatus status,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt
) {
}
