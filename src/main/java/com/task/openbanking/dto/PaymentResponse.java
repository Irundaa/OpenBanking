package com.task.openbanking.dto;

import com.task.openbanking.enums.PaymentStatus;
import java.util.UUID;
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
public class PaymentResponse {
  private UUID paymentId;
  private PaymentStatus status;
}
