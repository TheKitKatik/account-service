package com.typobank.account.entity;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountTest {

    @Test
    void createsAccountWithTwoDecimalPlaces() {
        Account account = new Account("Иван Петров", new BigDecimal("100"), AccountStatus.HALF_BLOODS);

        assertEquals("Иван Петров", account.getFio());
        assertEquals(new BigDecimal("100.00"), account.getBalance());
        assertEquals(AccountStatus.HALF_BLOODS, account.getStatus());
    }

    @Test
    void updatesAccountDetailsAndPreservesCreationTime() {
        Account account = new Account("Иван Петров", new BigDecimal("100"), AccountStatus.HALF_BLOODS);
        Instant createdAt = account.getCreatedAt();

        account.update("Иван Соколов", new BigDecimal("250.5"), AccountStatus.MUGGLES);

        assertEquals("Иван Соколов", account.getFio());
        assertEquals(new BigDecimal("250.50"), account.getBalance());
        assertEquals(AccountStatus.MUGGLES, account.getStatus());
        assertEquals(createdAt, account.getCreatedAt());
    }
}
