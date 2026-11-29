package com.devcore.chronova.webhook;

import com.devcore.chronova.webhook.enums.WebhookEventType;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class WebhookEventTypeConverter implements AttributeConverter<WebhookEventType, String> {
  
  @Override
  public String convertToDatabaseColumn(WebhookEventType type) {
    return type == null ? null : type.getValue();
  }

  @Override
  public WebhookEventType convertToEntityAttribute(String value) {
    return value == null ? null : WebhookEventType.fromValue(value);
  }
  
}
