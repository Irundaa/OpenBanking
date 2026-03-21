package com.task.openbanking.service.impl;

import com.task.openbanking.client.ExternalBankingClient;
import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;
import com.task.openbanking.entity.Payment;
import com.task.openbanking.enums.PaymentStatus;
import com.task.openbanking.mapper.PaymentMapper;
import com.task.openbanking.repository.PaymentRepository;
import com.task.openbanking.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class PaymentServiceImpl implements PaymentService {

  private final PaymentRepository paymentRepository;
  private final PaymentMapper paymentMapper;
  private final ExternalBankingClient externalBankingClient;

  @Override
  public PaymentResponse initiate(PaymentRequest paymentRequest) {
    Payment payment = paymentMapper.toEntity(paymentRequest);
    payment.setStatus(PaymentStatus.PENDING);
    payment = paymentRepository.save(payment);
    BalanceResponse balanceResponse = externalBankingClient.getBalance(paymentRequest
        .getSourceIban());
    if (balanceResponse.getAmount().compareTo(payment.getAmount()) < 0) {
      payment.setStatus(PaymentStatus.REJECTED);
      payment = paymentRepository.save(payment);
      return paymentMapper.toResponse(payment);
    }

    try {
      var bankResponse = externalBankingClient.initiatePayment(paymentRequest);
      payment.setExternalPaymentId(bankResponse.get("externalPaymentId"));
      if ("COMPLETED".equals(bankResponse.get("status"))) {
        payment.setStatus(PaymentStatus.COMPLETED);
      } else {
        payment.setStatus(PaymentStatus.FAILED);
      }
    } catch (Exception e) {
      log.error("Bank call failed for payment {}: {}", payment.getId(), e.getMessage());
      payment.setStatus(PaymentStatus.FAILED);
    }

    Payment savedPayment = paymentRepository.save(payment);
    return paymentMapper.toResponse(savedPayment);
  }
}
