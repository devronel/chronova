package com.devcore.chronova.apiKey;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import com.devcore.chronova.merchant.model.Merchant;

public class ApiKeyAuthentication extends AbstractAuthenticationToken {

  private final Merchant merchant;

  public ApiKeyAuthentication(Merchant merchant){
    super(List.of());
    this.merchant = merchant;
    setAuthenticated(true);
  }

  @Override
  public @Nullable Object getCredentials() {
    return null;
  }

  @Override
  public @Nullable Object getPrincipal() {
    return merchant;
  }



}
