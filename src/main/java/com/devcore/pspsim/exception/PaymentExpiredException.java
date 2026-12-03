package com.devcore.pspsim.exception;

public class PaymentExpiredException extends RuntimeException {
  public PaymentExpiredException(String message){
    super(message);
  }
}
