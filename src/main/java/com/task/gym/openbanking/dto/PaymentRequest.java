package com.task.gym.openbanking.dto;

import java.math.BigDecimal;
import com.task.gym.openbanking.enums.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"sourceIban", "targetIban"})
public class PaymentRequest {
  @NotBlank(message = "Source IBAN is required")
  private String sourceIban;

  @NotBlank(message = "Target IBAN is required")
  private String targetIban;

  @NotNull
  @Positive(message = "Amount must be greater than zero")
  private BigDecimal amount;

  @NotNull(message = "Currency is required")
  private Currency currency;
}
