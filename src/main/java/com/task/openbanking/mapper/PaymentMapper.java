package com.task.openbanking.mapper;

import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;
import com.task.openbanking.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper interface for converting between Payment entity and its corresponding DTOs.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

  /**
   * Converts a PaymentRequest DTO to a Payment entity.
   *
   * @param request the payment request DTO containing initiation details
   * @return the mapped Payment entity
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "externalPaymentId", ignore = true)
  Payment toEntity(PaymentRequest request);

  /**
   * Converts a Payment entity to a PaymentResponse DTO.
   *
   * @param payment the Payment entity representing the transaction state
   * @return the mapped PaymentResponse DTO
   */
  @Mapping(source = "id", target = "paymentId")
  PaymentResponse toResponse(Payment payment);
}
