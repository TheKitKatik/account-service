package com.typobank.account.service;

import com.typobank.account.dto.AccountRequest;
import com.typobank.account.dto.AccountResponse;
import com.typobank.account.entity.Account;
import com.typobank.account.exception.AccountNotFoundException;
import com.typobank.account.mapper.AccountMapper;
import com.typobank.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository repository;
    private final AccountMapper mapper;

    public List<AccountResponse> list() {
        return mapper.toResponses(repository.findAll(Sort.by("id")));
    }

    public AccountResponse get(long id) {
        Account account = repository.findById(id)
                .orElseThrow(AccountNotFoundException::new);
        return mapper.toResponse(account);
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        Account account = new Account(request.fio(), request.balance(), request.status());
        return mapper.toResponse(repository.save(account));
    }

    @Transactional
    public AccountResponse update(long id, AccountRequest request) {
        Account account = getForWrite(id);
        account.update(request.fio(), request.balance(), request.status());
        return mapper.toResponse(account);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(getForWrite(id));
    }

    private Account getForWrite(long id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(AccountNotFoundException::new);
    }
}
