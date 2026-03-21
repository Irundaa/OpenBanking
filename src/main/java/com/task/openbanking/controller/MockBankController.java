package com.task.openbanking.controller;

import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.TransactionDto;
import com.task.openbanking.enums.Currency;
import com.task.openbanking.enums.Direction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mock External Bank API.
 * Simulates a third-party OpenBanking/PSD2 provider.
 */
@RestController
@RequestMapping(path = "/mock-bank/api/v1")
public class MockBankController {

  @GetMapping("/accounts/{accountId}/balance")
  public ResponseEntity<BalanceResponse> getAccountBalance(@PathVariable String accountId) {
    BalanceResponse balance = BalanceResponse.builder()
        .amount(new BigDecimal("1000.00"))
        .currency(Currency.EUR)
        .build();

    return ResponseEntity.ok(balance);
  }

  @GetMapping("/accounts/{accountId}/transactions")
  public ResponseEntity<List<TransactionDto>> getAccountTransactions(
      @PathVariable String accountId) {
    List<TransactionDto> transactions = List.of(
        TransactionDto.builder()
            .transactionId(UUID.randomUUID().toString())
            .amount(new BigDecimal("150.00"))
            .currency(Currency.EUR)
            .direction(Direction.DEBIT)
            .timestamp(LocalDateTime.now().minusDays(1))
            .build(),
        TransactionDto.builder()
            .transactionId(UUID.randomUUID().toString())
            .amount(new BigDecimal("500.00"))
            .currency(Currency.EUR)
            .direction(Direction.CREDIT)
            .timestamp(LocalDateTime.now().minusDays(2))
            .build()
    );

    return ResponseEntity.ok(transactions);
  }

  @PostMapping("/payments")
  public ResponseEntity<Map<String, String>> processPayment(@RequestBody PaymentRequest request) {
    if (request.getAmount().compareTo(new BigDecimal("1000.00")) > 0) {
      return ResponseEntity.badRequest().body(Map.of(
          "externalPaymentId", UUID.randomUUID().toString(),
          "status", "REJECTED",
          "message", "Insufficient funds"
      ));
    }

    return ResponseEntity.ok(Map.of(
        "externalPaymentId", UUID.randomUUID().toString(),
        "status", "COMPLETED"
    ));
  }
}
