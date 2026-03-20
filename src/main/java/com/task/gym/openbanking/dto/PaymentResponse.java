package com.task.gym.openbanking.dto;

import java.util.UUID;
import com.task.gym.openbanking.enums.PaymentStatus;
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
