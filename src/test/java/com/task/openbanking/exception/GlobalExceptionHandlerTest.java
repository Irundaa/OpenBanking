package com.task.openbanking.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.task.openbanking.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

  @Mock
  private HttpServletRequest request;

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void handleExternalBankExceptionReturnsInternalServerError() {
    String uri = "/api/accounts/test/balance";
    String errorMessage = "Bank connection failed";
    ExternalBankException ex = new ExternalBankException(errorMessage);

    when(request.getRequestURI()).thenReturn(uri);

    ResponseEntity<ErrorResponse> response = handler.handleExternalBankException(ex, request);

    assertAll(
        () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
        () -> assertThat(response.getBody()).isNotNull(),
        () -> assertThat(response.getBody().getMessage()).isEqualTo(errorMessage),
        () -> assertThat(response.getBody().getPath()).isEqualTo(uri),
        () -> assertThat(response.getBody().getError()).isEqualTo("Internal Server Error")
    );
  }

  @Test
  void handleValidationExceptionReturnsBadRequestWithDetails() {
    String uri = "/api/payments/initiate";
    MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
    BindingResult bindingResult = mock(BindingResult.class);
    FieldError fieldError = new FieldError("req", "amount", "must not be null");

    when(request.getRequestURI()).thenReturn(uri);
    when(ex.getBindingResult()).thenReturn(bindingResult);
    when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

    ResponseEntity<ErrorResponse> response = handler.handleValidationException(ex, request);

    assertAll(
        () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST),
        () -> assertThat(response.getBody()).isNotNull(),
        () -> assertThat(response.getBody().getMessage()).isEqualTo("amount: must not be null"),
        () -> assertThat(response.getBody().getPath()).isEqualTo(uri)
    );
  }

  @Test
  void handleGenericExceptionReturnsInternalServerErrorWithDefaultMessage() {
    String uri = "/api/payments/initiate";
    Exception ex = new Exception("Unexpected system failure");

    when(request.getRequestURI()).thenReturn(uri);

    ResponseEntity<ErrorResponse> response = handler.handleGenericException(ex, request);

    assertAll(
        () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
        () -> assertThat(response.getBody()).isNotNull(),
        () -> assertThat(response.getBody().getMessage()).isEqualTo("An unexpected error occurred"),
        () -> assertThat(response.getBody().getPath()).isEqualTo(uri)
    );
  }
}
