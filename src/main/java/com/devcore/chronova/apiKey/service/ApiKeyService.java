package com.devcore.chronova.apiKey.service;

import org.springframework.stereotype.Service;

import com.devcore.chronova.apiKey.model.ApiKey;
import com.devcore.chronova.apiKey.repository.ApiKeyRepository;

@Service
public class ApiKeyService {

  private final ApiKeyRepository apiKeyRepository;

  public ApiKeyService(ApiKeyRepository apiKeyRepository){
    this.apiKeyRepository = apiKeyRepository;
  }

  public ApiKey authenticate(String rawKey){

    ApiKey apiKey = apiKeyRepository.findByKeyHashAndRevokedAtNull(rawKey);

    return apiKey;
  }


  public String test(){
    return "Api key is valid";
  }

}
