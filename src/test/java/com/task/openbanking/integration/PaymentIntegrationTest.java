package com.task.openbanking.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.task.openbanking.client.ExternalBankingClient;
import com.task.openbanking.dto.BalanceResponse;
import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.entity.Payment;
import com.task.openbanking.enums.Currency;
import com.task.openbanking.enums.PaymentStatus;
import com.task.openbanking.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private PaymentRepository paymentRepository;

  @Autowired
  private ObjectMapper objectMapper;

  @MockBean
  private ExternalBankingClient externalBankingClient;

  @Test
  void shouldCreatePaymentAndSaveToDb() throws Exception {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA111222");
    request.setTargetIban("UA333444");
    request.setAmount(new BigDecimal("100.00"));
    request.setCurrency(Currency.EUR);

    BalanceResponse balance = new BalanceResponse();
    balance.setAmount(new BigDecimal("1000.00"));

    when(externalBankingClient.getBalance(anyString())).thenReturn(balance);
    when(externalBankingClient.initiatePayment(any(PaymentRequest.class)))
        .thenReturn(Map.of("externalPaymentId", "EXT-INTEG-1", "status", "COMPLETED"));

    mockMvc.perform(post("/api/payments/initiate")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("COMPLETED"))
        .andExpect(jsonPath("$.paymentId").exists());

    Payment savedPayment = paymentRepository.findAll().stream()
        .filter(p -> "UA111222".equals(p.getSourceIban()))
        .findFirst()
        .orElseThrow();

    assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
    assertThat(savedPayment.getExternalPaymentId()).isEqualTo("EXT-INTEG-1");
  }

  @Test
  void shouldRejectPaymentWhenInsufficientFunds() throws Exception {
    PaymentRequest request = new PaymentRequest();
    request.setSourceIban("UA_POOR");
    request.setTargetIban("UA999000");
    request.setAmount(new BigDecimal("9999.99"));
    request.setCurrency(Currency.EUR);

    BalanceResponse lowBalance = new BalanceResponse();
    lowBalance.setAmount(new BigDecimal("1.00"));

    when(externalBankingClient.getBalance("UA_POOR")).thenReturn(lowBalance);

    mockMvc.perform(post("/api/payments/initiate")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("REJECTED"));

    boolean exists = paymentRepository.findAll().stream()
        .anyMatch(p -> "UA_POOR".equals(p.getSourceIban())
            && p.getStatus() == PaymentStatus.REJECTED);

    assertThat(exists).isTrue();
  }
}