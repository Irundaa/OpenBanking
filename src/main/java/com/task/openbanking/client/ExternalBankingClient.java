package com.task.openbanking.client;

import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.TransactionDto;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Client component for interacting with the external mock banking API.
 * Handles HTTP requests for account balances, transactions, and payment initiations.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExternalBankingClient {

  private final WebClient webClient;

  /**
   * Retrieves the current balance for the specified account.
   *
   * @param iban the IBAN of the target account
   * @return a {@link BalanceResponse} containing the amount and currency
   */
  public BalanceResponse getBalance(String iban) {
    log.info("Calling external bank to get balance for IBAN: {}", iban);
    return webClient.get()
        .uri("/accounts/{accountId}/balance", iban)
        .retrieve()
        .bodyToMono(BalanceResponse.class)
        .block();
  }

  /**
   * Retrieves the latest transactions for the specified account.
   *
   * @param iban the IBAN of the target account
   * @return a list of {@link TransactionDto} representing the recent transactions
   */
  public List<TransactionDto> getTransactions(String iban) {
    log.info("Calling external bank to get transactions for IBAN: {}", iban);
    return webClient.get()
        .uri("/accounts/{accountId}/transactions", iban)
        .retrieve()
        .bodyToFlux(TransactionDto.class)
        .collectList()
        .block();
  }

  /**
   * Initiates a payment transfer through the external banking API.
   * Catches external Bad Request responses to handle business logic rejections
   * (e.g., insufficient funds).
   *
   * @param request the payment details containing source, target, amount, and currency
   * @return a map containing the external payment ID and the processing status
   */
  public Map<String, String> initiatePayment(PaymentRequest request) {
    log.info("Calling external bank to initiate payment");
    try {
      return webClient.post()
          .uri("/payments")
          .bodyValue(request)
          .retrieve()
          .bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
          .block();
    } catch (WebClientResponseException.BadRequest e) {
      log.error("External bank rejected the payment: {}", e.getResponseBodyAsString());
      return e.getResponseBodyAs(new ParameterizedTypeReference<Map<String, String>>() {});
    }
  }
}
