package com.task.openbanking.service.impl;

import com.task.openbanking.client.ExternalBankingClient;
import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.TransactionDto;
import com.task.openbanking.exception.ExternalBankException;
import com.task.openbanking.service.AccountService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

  private final ExternalBankingClient externalBankingClient;

  @Override
  public BalanceResponse getBalance(String accountId) {
    log.info("Requesting balance for account: {}", accountId);
    try {
      return externalBankingClient.getBalance(accountId);
    } catch (Exception e) {
      log.error("Failed to retrieve balance for account {}: {}", accountId, e.getMessage());
      throw new ExternalBankException("Failed to communicate with external bank for account: "
          + accountId, e);
    }
  }

  @Override
  public List<TransactionDto> getTransactions(String accountId) {
    log.info("Requesting transactions for account: {}", accountId);
    try {
      return externalBankingClient.getTransactions(accountId);
    } catch (Exception e) {
      log.error("Failed to retrieve transactions for account {}: {}", accountId, e.getMessage());
      throw new ExternalBankException("Failed to communicate with external bank for account: "
          + accountId, e);
    }
  }
}
