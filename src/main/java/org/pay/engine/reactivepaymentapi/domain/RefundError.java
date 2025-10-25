package org.pay.engine.reactivepaymentapi.domain;

import lombok.Builder;

@Builder
public class RefundError {

  String error;
  String message;
}
