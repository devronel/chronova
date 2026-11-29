package com.devcore.chronova.webhook.enums;

public enum WebhookEventType {

  PAYMENT_SUCCEEDED("payment.succeeded"),
  PAYMENT_FAILED("payment.failed"),
  PAYMENT_EXPIRED("payment.expired"),
  PAYMENT_REFUNDED("payment.refunded");

  private final String value;

  WebhookEventType(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  public static WebhookEventType fromValue(String value) {
    for (WebhookEventType type : values()) {
        if (type.value.equals(value)) {
            return type;
        }
    }
    throw new IllegalArgumentException("Unknown event type: " + value);
  }
}
