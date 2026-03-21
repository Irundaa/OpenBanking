package com.task.openbanking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.task.openbanking.client.ExternalBankingClient;
import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.TransactionDto;
import com.task.openbanking.enums.Currency;
import com.task.openbanking.exception.ExternalBankException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

  @Mock
  private ExternalBankingClient externalBankingClient;

  @InjectMocks
  private AccountServiceImpl accountService;

  @Test
  void getBalanceReturnsBalanceSuccessfully() {
    String accountId = "UA1234567890";
    BalanceResponse mockResponse = new BalanceResponse();
    mockResponse.setAmount(new BigDecimal("1000.00"));
    mockResponse.setCurrency(Currency.EUR);

    when(externalBankingClient.getBalance(accountId)).thenReturn(mockResponse);

    BalanceResponse result = accountService.getBalance(accountId);

    assertAll(
        () -> assertThat(result).isNotNull(),
        () -> assertThat(result.getAmount()).isEqualTo(new BigDecimal("1000.00")),
        () -> assertThat(result.getCurrency()).isEqualTo(Currency.EUR)
    );

    verify(externalBankingClient, times(1)).getBalance(accountId);
  }

  @Test
  void getBalanceThrowsExternalBankExceptionWhenClientFails() {
    String accountId = "UA1234567890";

    when(externalBankingClient.getBalance(accountId))
        .thenThrow(new RuntimeException("Connection timeout"));

    assertThatThrownBy(() -> accountService.getBalance(accountId))
        .isInstanceOf(ExternalBankException.class)
        .hasMessageContaining("Failed to communicate with external bank for account: "
            + accountId);

    verify(externalBankingClient, times(1)).getBalance(accountId);
  }

  @Test
  void getTransactionsReturnsTransactionsSuccessfully() {
    TransactionDto transaction = new TransactionDto();
    transaction.setTransactionId("TXN123");
    transaction.setAmount(new BigDecimal("50.00"));
    transaction.setCurrency(Currency.EUR);
    List<TransactionDto> mockResponse = List.of(transaction);
    String accountId = "UA1234567890";

    when(externalBankingClient.getTransactions(accountId)).thenReturn(mockResponse);

    List<TransactionDto> result = accountService.getTransactions(accountId);

    assertAll(
        () -> assertThat(result).isNotNull(),
        () -> assertThat(result).hasSize(1),
        () -> assertThat(result.get(0).getTransactionId()).isEqualTo("TXN123"),
        () -> assertThat(result.get(0).getAmount()).isEqualTo(new BigDecimal("50.00")),
        () -> assertThat(result.get(0).getCurrency()).isEqualTo(Currency.EUR)
    );

    verify(externalBankingClient, times(1)).getTransactions(accountId);
  }

  @Test
  void getTransactionsThrowsExternalBankExceptionWhenClientFails() {
    String accountId = "UA1234567890";

    when(externalBankingClient.getTransactions(accountId))
        .thenThrow(new RuntimeException("Connection timeout"));

    assertThatThrownBy(() -> accountService.getTransactions(accountId))
        .isInstanceOf(ExternalBankException.class)
        .hasMessageContaining("Failed to communicate with external bank for account: "
            + accountId);

    verify(externalBankingClient, times(1)).getTransactions(accountId);
  }
}
