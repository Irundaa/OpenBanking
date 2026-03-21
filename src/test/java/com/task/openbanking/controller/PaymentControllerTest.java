package com.task.openbanking.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;
import com.task.openbanking.service.PaymentService;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

  @Mock
  private PaymentService paymentService;

  @InjectMocks
  private PaymentController paymentController;

  @Test
  void initiatePaymentReturnsCreatedAndPaymentResponse() {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA1234567890");
    request.setAmount(new BigDecimal("100.00"));

    PaymentResponse mockResponse = new PaymentResponse();
    mockResponse.setPaymentId(UUID.randomUUID());

    when(paymentService.initiate(request)).thenReturn(mockResponse);

    ResponseEntity<PaymentResponse> response = paymentController.initiatePayment(request);

    assertAll(
        () -> assertThat(response).isNotNull(),
        () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED),
        () -> assertThat(response.getBody()).isEqualTo(mockResponse)
    );

    verify(paymentService, times(1)).initiate(request);
  }
}
