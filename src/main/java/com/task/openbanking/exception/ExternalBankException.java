package com.task.openbanking.exception;

/**
 * Custom exception thrown when communication with the external banking API fails.
 */
public class ExternalBankException extends RuntimeException {

  public ExternalBankException(String message) {
    super(message);
  }

  public ExternalBankException(String message, Throwable cause) {
    super(message, cause);
  }
}
