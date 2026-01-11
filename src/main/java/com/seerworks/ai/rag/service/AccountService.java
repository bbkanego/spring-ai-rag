package com.seerworks.ai.rag.service;

import com.seerworks.ai.rag.dao.AccountDao;
import com.seerworks.ai.rag.dto.AccountDto;
import com.seerworks.ai.rag.model.Account;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService extends BaseService {

    private final AccountDao accountDao;

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    public List<Account> geAccounts() {
        return this.accountDao.findAll();
    }

    public Account saveAccount(AccountDto accountDto) {
        Account account = this.getModelMapper().map(accountDto, Account.class);
        return this.accountDao.save(account);
    }

}
