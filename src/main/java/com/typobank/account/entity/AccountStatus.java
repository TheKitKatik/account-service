package com.typobank.account.entity;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;

public enum AccountStatus {
    MUGGLES("Muggles"),
    HALF_BLOODS("Half-bloods"),
    PURE_BLOODS("Pure-bloods");

    @EnumeratedValue
    private final String value;

    AccountStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String value() {
        return value;
    }
}
