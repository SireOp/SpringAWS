package com.example.springaws.controller;

import com.example.springaws.model.Account;
import com.example.springaws.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Accounts", description = "Account operations that emit SQS events")
@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }


    @Operation(summary = "Create a new account")
    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Map<String, String> body) {
        String accountNumber = body.get("accountNumber");
        String ownerName = body.get("ownerName");
        BigDecimal initial = new BigDecimal(body.getOrDefault("initialBalance", "0"));

        return ResponseEntity.ok(service.createAccount(accountNumber, ownerName, initial));
    }

    @Operation(summary = "Deposit funds into an account")
    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable String accountNumber,
            @RequestBody Map<String, String> body
    ) {
        BigDecimal amount = new BigDecimal(body.get("amount"));
        return ResponseEntity.ok(service.deposit(accountNumber, amount));
    }


    @Operation(summary = "Get account details")
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> get(@PathVariable String accountNumber) {
        Account acc = service.getAccount(accountNumber);
        return acc != null ? ResponseEntity.ok(acc) : ResponseEntity.notFound().build();
    }
}
