package com.typobank.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.typobank.account.config.ContainersConfig;
import com.typobank.account.dto.AccountRequest;
import com.typobank.account.entity.Account;
import com.typobank.account.entity.AccountStatus;
import com.typobank.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Optional;

@SpringBootTest
@Import(ContainersConfig.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AccountControllerIT {

    @Autowired
    private AccountRepository repository;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void preRunTest(){
        repository.deleteAll();
    }

    @Test
    void shouldCreateAccount() throws Exception{
        AccountRequest request = new AccountRequest("Чувак", new BigDecimal("3000.00"), AccountStatus.HALF_BLOODS);

        mockMvc.perform(post("/api/accounts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fio").value(request.fio()));


        Optional<Account> result = repository.findByFio(request.fio());

        assertTrue(result.isPresent());
        assertEquals(request.fio(), result.get().getFio());
        assertEquals(request.balance(), result.get().getBalance());
        assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject(
                "SELECT is_pushed FROM account_create_outbox WHERE account_id = ?",
                Boolean.class, result.get().getId()));
    }
}
