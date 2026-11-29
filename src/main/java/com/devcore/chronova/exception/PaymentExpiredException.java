package com.devcore.chronova.exception;

public class PaymentExpiredException extends RuntimeException {
  public PaymentExpiredException(String message){
    super(message);
  }
}
