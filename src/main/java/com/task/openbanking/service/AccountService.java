package com.task.openbanking.service;

import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.TransactionDto;
import java.util.List;

/**
 * Service interface for account-related operations.
 * Defines the contract for retrieving account balances and transaction history.
 */
public interface AccountService {

  /**
   * Retrieves the current balance for a specific account.
   *
   * @param accountId the unique identifier (e.g., IBAN) of the account
   * @return a {@link BalanceResponse} containing the current amount and currency
   */
  BalanceResponse getBalance(String accountId);

  /**
   * Retrieves the recent transaction history for a specific account.
   *
   * @param accountId the unique identifier (e.g., IBAN) of the account
   * @return a list of {@link TransactionDto} representing the recent transactions
   */
  List<TransactionDto> getTransactions(String accountId);
}
