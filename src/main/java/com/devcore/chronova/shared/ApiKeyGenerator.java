package com.devcore.chronova.shared;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public class ApiKeyGenerator {
  private static final SecureRandom secureRandom = new SecureRandom();
  private static final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
  
  public static String generateKey(){
    byte[] buffer = new byte[32];
    secureRandom.nextBytes(buffer);
    return encoder.encodeToString(buffer);
  }

  public static String sha256(String rawKey){
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e); 
    }
  }
}
