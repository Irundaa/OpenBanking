package com.task.openbanking.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.TransactionDto;
import com.task.openbanking.enums.Currency;
import com.task.openbanking.service.AccountService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

  @Mock
  private AccountService accountService;

  @InjectMocks
  private AccountController accountController;

  @Test
  void getBalanceReturnsOkAndBalanceResponse() {
    String accountId = "UA1234567890";
    BalanceResponse mockResponse = new BalanceResponse();
    mockResponse.setAmount(new BigDecimal("1000.00"));
    mockResponse.setCurrency(Currency.EUR);

    when(accountService.getBalance(accountId)).thenReturn(mockResponse);

    ResponseEntity<BalanceResponse> response = accountController.getBalance(accountId);

    assertAll(
        () -> assertThat(response).isNotNull(),
        () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK),
        () -> assertThat(response.getBody()).isEqualTo(mockResponse)
    );

    verify(accountService, times(1)).getBalance(accountId);
  }

  @Test
  void getTransactionsReturnsOkAndTransactionsList() {
    TransactionDto transaction = new TransactionDto();
    transaction.setTransactionId("TXN123");
    transaction.setAmount(new BigDecimal("50.00"));
    transaction.setCurrency(Currency.EUR);
    List<TransactionDto> mockResponse = List.of(transaction);
    String accountId = "UA1234567890";

    when(accountService.getTransactions(accountId)).thenReturn(mockResponse);

    ResponseEntity<List<TransactionDto>> response = accountController.getTransactions(accountId);

    assertAll(
        () -> assertThat(response).isNotNull(),
        () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK),
        () -> assertThat(response.getBody()).isEqualTo(mockResponse)
    );

    verify(accountService, times(1)).getTransactions(accountId);
  }
}
