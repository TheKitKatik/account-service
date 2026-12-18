package com.typobank.account.repository;

import com.typobank.account.config.ContainersConfig;
import com.typobank.account.entity.Account;
import com.typobank.account.entity.AccountStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(ContainersConfig.class)
@ActiveProfiles("test")
public class AccountRepositoryIT {

    @Autowired
    private AccountRepository repository;

    @Autowired
    private EntityManager em;

    @BeforeEach
    void preRunTest(){
        repository.deleteAll();
    }

    @Test
    void shouldCreateNewAccount() {
        Account account = new Account("Зубенко Михаил Петрович", new BigDecimal(4000), AccountStatus.MUGGLES);

        repository.saveAndFlush(account);
        long id = account.getId();

        em.clear();

        Optional<Account> accountFromBD = repository.findById(id);

        assertTrue(accountFromBD.isPresent());

    }
}
