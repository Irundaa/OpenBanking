package com.task.gym.openbanking.dto;

import java.math.BigDecimal;
import com.task.gym.openbanking.enums.Currency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BalanceResponse {
  private BigDecimal amount;
  private Currency currency;
}
