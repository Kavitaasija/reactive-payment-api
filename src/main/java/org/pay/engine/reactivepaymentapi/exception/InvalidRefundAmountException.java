package org.pay.engine.reactivepaymentapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNPROCESSABLE_ENTITY)
public class InvalidRefundAmountException extends RuntimeException {
  public InvalidRefundAmountException(String message) {
    super(message);
  }
}

