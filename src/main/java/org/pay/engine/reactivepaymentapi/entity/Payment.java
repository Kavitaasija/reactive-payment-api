package org.pay.engine.reactivepaymentapi.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("payment")
public class Payment implements Persistable<String> {
  @Id
  private String id;
  private double amount;
  private String currency;
  private String status;
  @Column("captured_amount")
  private double capturedAmount;
  
  @Transient
  private boolean isNew = true;
  
  @Override
  public String getId() {
    return id;
  }
  
  @Override
  @Transient
  public boolean isNew() {
    return isNew;
  }
  
  public Payment withIsNew(boolean isNew) {
    this.isNew = isNew;
    return this;
  }
}