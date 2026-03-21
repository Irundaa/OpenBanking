package com.task.openbanking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.task.openbanking.client.ExternalBankingClient;
import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;
import com.task.openbanking.entity.Payment;
import com.task.openbanking.enums.PaymentStatus;
import com.task.openbanking.mapper.PaymentMapper;
import com.task.openbanking.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

  @Mock
  private PaymentRepository paymentRepository;

  @Mock
  private PaymentMapper paymentMapper;

  @Mock
  private ExternalBankingClient externalBankingClient;

  @InjectMocks
  private PaymentServiceImpl paymentService;

  @Test
  void initiateCompletesPaymentSuccessfully() {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA123");
    request.setAmount(new BigDecimal("100.00"));

    Payment payment = new Payment();
    payment.setAmount(new BigDecimal("100.00"));

    BalanceResponse balance = new BalanceResponse();
    balance.setAmount(new BigDecimal("500.00"));

    PaymentResponse response = new PaymentResponse();
    response.setStatus(PaymentStatus.COMPLETED);

    when(paymentMapper.toEntity(request)).thenReturn(payment);
    when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
    when(externalBankingClient.getBalance("UA123")).thenReturn(balance);
    when(externalBankingClient.initiatePayment(request)).thenReturn(
        Map.of("externalPaymentId", "ext-1", "status", "COMPLETED")
    );
    when(paymentMapper.toResponse(payment)).thenReturn(response);

    PaymentResponse result = paymentService.initiate(request);

    assertAll(
        () -> assertThat(result).isNotNull(),
        () -> assertThat(result.getStatus()).isEqualTo(PaymentStatus.COMPLETED),
        () -> assertThat(payment.getStatus()).isEqualTo(PaymentStatus.COMPLETED),
        () -> assertThat(payment.getExternalPaymentId()).isEqualTo("ext-1")
    );

    verify(paymentRepository, times(2)).save(payment);
    verify(externalBankingClient, times(1)).initiatePayment(request);
  }

  @Test
  void initiateRejectsPaymentWhenInsufficientFunds() {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA123");
    request.setAmount(new BigDecimal("1000.00"));

    Payment payment = new Payment();
    payment.setAmount(new BigDecimal("1000.00"));

    BalanceResponse balance = new BalanceResponse();
    balance.setAmount(new BigDecimal("500.00"));

    PaymentResponse response = new PaymentResponse();
    response.setStatus(PaymentStatus.REJECTED);

    when(paymentMapper.toEntity(request)).thenReturn(payment);
    when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
    when(externalBankingClient.getBalance("UA123")).thenReturn(balance);
    when(paymentMapper.toResponse(payment)).thenReturn(response);

    PaymentResponse result = paymentService.initiate(request);

    assertAll(
        () -> assertThat(result).isNotNull(),
        () -> assertThat(result.getStatus()).isEqualTo(PaymentStatus.REJECTED),
        () -> assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REJECTED)
    );

    verify(paymentRepository, times(2)).save(payment);
    verify(externalBankingClient, never()).initiatePayment(any());
  }

  @Test
  void initiateFailsPaymentWhenBankReturnsFailedStatus() {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA123");
    request.setAmount(new BigDecimal("100.00"));

    Payment payment = new Payment();
    payment.setAmount(new BigDecimal("100.00"));

    BalanceResponse balance = new BalanceResponse();
    balance.setAmount(new BigDecimal("500.00"));

    PaymentResponse response = new PaymentResponse();
    response.setStatus(PaymentStatus.FAILED);

    when(paymentMapper.toEntity(request)).thenReturn(payment);
    when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
    when(externalBankingClient.getBalance("UA123")).thenReturn(balance);
    when(externalBankingClient.initiatePayment(request)).thenReturn(
        Map.of("externalPaymentId", "ext-2", "status", "FAILED")
    );
    when(paymentMapper.toResponse(payment)).thenReturn(response);

    PaymentResponse result = paymentService.initiate(request);

    assertAll(
        () -> assertThat(result).isNotNull(),
        () -> assertThat(result.getStatus()).isEqualTo(PaymentStatus.FAILED),
        () -> assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED),
        () -> assertThat(payment.getExternalPaymentId()).isEqualTo("ext-2")
    );

    verify(paymentRepository, times(2)).save(payment);
  }

  @Test
  void initiateFailsPaymentWhenBankClientThrowsException() {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA123");
    request.setAmount(new BigDecimal("100.00"));

    Payment payment = new Payment();
    payment.setId(UUID.randomUUID());
    payment.setAmount(new BigDecimal("100.00"));

    BalanceResponse balance = new BalanceResponse();
    balance.setAmount(new BigDecimal("500.00"));

    PaymentResponse response = new PaymentResponse();
    response.setStatus(PaymentStatus.FAILED);

    when(paymentMapper.toEntity(request)).thenReturn(payment);
    when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
    when(externalBankingClient.getBalance("UA123")).thenReturn(balance);
    when(externalBankingClient.initiatePayment(request))
        .thenThrow(new RuntimeException("API Down"));
    when(paymentMapper.toResponse(payment)).thenReturn(response);

    PaymentResponse result = paymentService.initiate(request);

    assertAll(
        () -> assertThat(result).isNotNull(),
        () -> assertThat(result.getStatus()).isEqualTo(PaymentStatus.FAILED),
        () -> assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED)
    );

    verify(paymentRepository, times(2)).save(payment);
  }
}
