package com.task.openbanking.service;

import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;

/**
 * Service interface for managing payment operations.
 * Defines the contract for initiating payments through the external banking API.
 */
public interface PaymentService {

  /**
   * Initiates a new payment transaction.
   * * This method checks the account balance, communicates with the external bank
   * to process the transfer, and saves the payment state to the database.
   *
   * @param paymentRequest the details of the payment (source, target, amount, currency)
   * @return a {@link PaymentResponse} containing the generated payment ID and final status
   */
  PaymentResponse initiate(PaymentRequest paymentRequest);
}
