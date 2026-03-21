package com.task.openbanking.controller;

import java.util.List;
import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.TransactionDto;
import com.task.openbanking.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(path = "api/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Controller", description = "Endpoints for retrieving account balances"
    + " and transaction history")
public class AccountController {

  private final AccountService accountService;

  @Operation(summary = "Get Account Balance", description = "Retrieves the current balance"
      + " for a specific account using its IBAN")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Balance retrieved successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid account ID supplied"),
      @ApiResponse(responseCode = "500", description = "Failed to communicate with the"
          + " external bank")
  })
  @GetMapping("/{accountId}/balance")
  public ResponseEntity<BalanceResponse> getBalance(
      @Parameter(description = "The unique IBAN of the account",
          example = "UA123456789012345678901234567")
      @PathVariable("accountId") String accountId) {
    log.info("Requesting balance for account: {}", accountId);
    BalanceResponse balance = accountService.getBalance(accountId);
    return ResponseEntity.status(HttpStatus.OK).body(balance);
  }

  @Operation(summary = "Get Account Transactions", description = "Retrieves the recent transaction"
      + " history for a specific account using its IBAN")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid account ID supplied"),
      @ApiResponse(responseCode = "500", description = "Failed to communicate with the"
          + " external bank")
  })
  @GetMapping("/{accountId}/transactions")
  public ResponseEntity<List<TransactionDto>> getTransactions(
      @Parameter(description = "The unique IBAN of the account",
          example = "UA123456789012345678901234567")
      @PathVariable("accountId") String accountId) {
    log.info("Requesting transactions for account: {}", accountId);
    List<TransactionDto> transactions = accountService.getTransactions(accountId);
    return ResponseEntity.status(HttpStatus.OK).body(transactions);
  }
}
