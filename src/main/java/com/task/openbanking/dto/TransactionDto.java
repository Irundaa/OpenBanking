package com.task.openbanking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.task.openbanking.enums.Currency;
import com.task.openbanking.enums.Direction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"transactionId"})
public class TransactionDto {
  private String transactionId;
  private BigDecimal amount;
  private Currency currency;
  private Direction direction;
  private LocalDateTime timestamp;
}
