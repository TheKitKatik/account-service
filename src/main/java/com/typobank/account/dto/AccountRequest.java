package com.typobank.account.dto;

import com.typobank.account.entity.AccountStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AccountRequest(
        @NotBlank @Size(max = 255) String fio,
        @NotNull @Digits(integer = 17, fraction = 2) BigDecimal balance,
        @NotNull AccountStatus status
) {
}
