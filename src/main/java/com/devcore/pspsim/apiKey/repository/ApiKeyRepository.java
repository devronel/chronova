package com.devcore.pspsim.apiKey.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devcore.pspsim.apiKey.model.ApiKey;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

  ApiKey findByKeyHashAndRevokedAtNull(String keyHash);

}
