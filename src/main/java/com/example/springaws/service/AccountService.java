package com.example.springaws.service;

import com.example.springaws.model.Account;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AccountService {

    // Thread-safe in-memory store: accountNumber -> Account
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    private final SqsClient sqsClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${sqs.account-events-queue-url}")
    private String queueUrl;

    public AccountService(SqsClient sqsClient) {
        this.sqsClient = sqsClient;
    }

    public Account createAccount(String accountNumber, String ownerName, BigDecimal initialBalance) {
        Account acc = new Account(accountNumber, ownerName, initialBalance);
        accounts.put(accountNumber, acc);

        publishEvent("ACCOUNT_CREATED", acc, initialBalance);
        return acc;
    }

    public Account deposit(String accountNumber, BigDecimal amount) {
        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }

        acc.setBalance(acc.getBalance().add(amount));
        publishEvent("FUNDS_ADDED", acc, amount);

        return acc;
    }

    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    private void publishEvent(String eventType, Account acc, BigDecimal deltaAmount) {
        String timestamp = Instant.now().toString();
        String message = String.format(
                "Bank event: %s%n" +
                        "Account: %s (%s)%n" +
                        "Change: %s%n" +
                        "New balance: %s%n" +
                        "Time: %s",
                eventType,
                acc.getAccountNumber(),
                acc.getOwnerName(),
                deltaAmount.toPlainString(),
                acc.getBalance().toPlainString(),
                timestamp
        );

        SendMessageRequest request = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(message)
                .build();

        sqsClient.sendMessage(request);
    }
}
