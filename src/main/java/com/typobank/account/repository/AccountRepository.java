package com.typobank.account.repository;

import com.typobank.account.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from Account account where account.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") long id);

    @Modifying
    @Query(nativeQuery = true, value = """
            UPDATE accounts
            SET balance = balance + :amount, updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
            """)
    int incrementBalance(@Param("id") long id, @Param("amount") BigDecimal amount);

    Optional<Account> findByFio(String fio);
}
