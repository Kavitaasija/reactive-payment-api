package org.pay.engine.reactivepaymentapi.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Refund {
  private String id;
  private String paymentId;
  private double amount;
  private String status; // e.g., "INITIATED", "SUCCESS", "FAILED"
}