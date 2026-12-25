package com.typobank.account.dto;

public record AccountEvent(Content content) {
    public record Content(long accountId) {
    }
}
