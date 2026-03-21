package com.task.openbanking.dto;

import java.math.BigDecimal;
import com.task.openbanking.enums.Currency;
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
