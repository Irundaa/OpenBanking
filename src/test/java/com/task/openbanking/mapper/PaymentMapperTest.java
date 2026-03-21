package com.task.openbanking.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;
import com.task.openbanking.entity.Payment;
import com.task.openbanking.enums.Currency;
import com.task.openbanking.enums.PaymentStatus;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PaymentMapperTest {

  private final PaymentMapper paymentMapper = new PaymentMapperImpl();

  @Test
  void toEntityMapsPaymentRequestToPaymentAndIgnoresConfiguredFields() {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA123456");
    request.setTargetIban("UA654321");
    request.setAmount(new BigDecimal("150.00"));
    request.setCurrency(Currency.USD);

    Payment payment = paymentMapper.toEntity(request);

    assertAll(
        () -> assertThat(payment).isNotNull(),
        () -> assertThat(payment.getSourceIban()).isEqualTo("UA123456"),
        () -> assertThat(payment.getTargetIban()).isEqualTo("UA654321"),
        () -> assertThat(payment.getAmount()).isEqualTo(new BigDecimal("150.00")),
        () -> assertThat(payment.getCurrency()).isEqualTo(Currency.USD),
        () -> assertThat(payment.getId()).isNull(),
        () -> assertThat(payment.getStatus()).isNull(),
        () -> assertThat(payment.getCreatedAt()).isNull(),
        () -> assertThat(payment.getExternalPaymentId()).isNull()
    );
  }

  @Test
  void toEntity_ReturnsNullWhenRequestIsNull() {
    Payment payment = paymentMapper.toEntity(null);

    assertThat(payment).isNull();
  }

  @Test
  void toResponseMapsPaymentToPaymentResponse() {
    Payment payment = new Payment();
    UUID paymentId = UUID.randomUUID();
    payment.setId(paymentId);
    payment.setStatus(PaymentStatus.COMPLETED);

    PaymentResponse response = paymentMapper.toResponse(payment);

    assertAll(
        () -> assertThat(response).isNotNull(),
        () -> assertThat(response.getPaymentId()).isEqualTo(paymentId),
        () -> assertThat(response.getStatus()).isEqualTo(PaymentStatus.COMPLETED)
    );
  }

  @Test
  void toResponseReturnsNullWhenPaymentIsNull() {
    PaymentResponse response = paymentMapper.toResponse(null);

    assertThat(response).isNull();
  }
}
