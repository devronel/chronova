package com.devcore.chronova.exception;

public class PaymentNotPayableException extends RuntimeException {
  public PaymentNotPayableException(String message){
    super(message);
  }
}
