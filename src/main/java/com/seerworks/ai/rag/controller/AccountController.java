package com.seerworks.ai.rag.controller;

import com.seerworks.ai.rag.dto.AccountDto;
import com.seerworks.ai.rag.service.AccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping({ "/", "" })
    public AccountDto createAccount(@RequestBody AccountDto accountDto) {
        return this.accountService.getModelMapper().map(
                this.accountService.saveAccount(accountDto), AccountDto.class);
    }

    @GetMapping({ "/", "" })
    public List<AccountDto> getAccounts() {
        return this.accountService.geAccounts().stream()
                .map(account -> this.accountService.getModelMapper().map(account, AccountDto.class))
                .collect(Collectors.toList());
    }

}
