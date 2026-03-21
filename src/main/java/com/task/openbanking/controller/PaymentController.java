package com.task.openbanking.controller;

import com.task.openbanking.dto.PaymentRequest;
import com.task.openbanking.dto.PaymentResponse;
import com.task.openbanking.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(path = "api/payments")
@RequiredArgsConstructor
@Tag(
    name = "Payment Controller",
    description = "Endpoints for initiating and managing payments"
)
public class PaymentController {

  private final PaymentService paymentService;

  @Operation(
      summary = "Initiate Payment",
      description = "Initiates a new payment transaction to an external bank API"
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Payment initiated successfully"),
      @ApiResponse(responseCode = "400", description = "Validation failed for request data"),
      @ApiResponse(responseCode = "500", description = "External bank communication failed")
  })
  @PostMapping("/initiate")
  public ResponseEntity<PaymentResponse> initiatePayment(
      @Valid @RequestBody PaymentRequest paymentRequest) {

    log.info("Initiating payment request for amount: {}", paymentRequest.getAmount());
    PaymentResponse response = paymentService.initiate(paymentRequest);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}
