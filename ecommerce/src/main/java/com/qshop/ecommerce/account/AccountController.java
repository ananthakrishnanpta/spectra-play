package com.qshop.ecommerce.account;

import com.qshop.ecommerce.rbac.Has;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    @PreAuthorize(Has.ACCOUNT_READ)
    public AccountResponse me() {
        return accountService.me();
    }

    @PostMapping("/sync")
    @PreAuthorize(Has.ACCOUNT_READ)
    public AccountResponse sync() {
        return accountService.sync();
    }

    @PostMapping("/view/{productId}")
    @PreAuthorize(Has.ACCOUNT_READ)
    public AccountResponse recordView(@PathVariable Long productId) {
        return accountService.recordView(productId);
    }
}
