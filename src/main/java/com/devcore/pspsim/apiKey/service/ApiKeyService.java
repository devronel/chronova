package com.devcore.pspsim.apiKey.service;

import org.springframework.stereotype.Service;

import com.devcore.pspsim.apiKey.model.ApiKey;
import com.devcore.pspsim.apiKey.repository.ApiKeyRepository;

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
