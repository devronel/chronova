package com.devcore.chronova.webhook;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WebhookSecret {

  private static String masterKey;
  
  private static final String AES_GCM_ALGO = "AES/GCM/NoPadding";
  private static final int IV_LENGTH_BYTES = 12;      // 96-bit IV
  private static final int AUTH_TAG_LENGTH_BITS = 128; // 16-byte Auth Tag
  private static final HexFormat HEX = HexFormat.of();
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  @Value("${ENCRYPTION_MASTER_KEY}")
  public void setMasterKey(String secret){
    WebhookSecret.masterKey = secret;
  }

  // Get my 64 character hex string and return the raw 32 byte
  private static SecretKeySpec getMasterKey() {
    String hexKey = masterKey;
    if (hexKey == null || hexKey.length() != 64) {
      throw new IllegalStateException("ENCRYPTION_MASTER_KEY must be a 64-character hex string");
    }
    byte[] keyBytes = HEX.parseHex(hexKey);
    return new SecretKeySpec(keyBytes, "AES");
  }


  // Generate new webhook key
  public static String generateMerchantWebhookKey() {
    byte[] randomBytes = new byte[24];
    SECURE_RANDOM.nextBytes(randomBytes);
    return "whsec_" + HEX.formatHex(randomBytes);
  }


  /**
   * Encrypt merchant webhook secret AES-GCM
   * 
   * Encrypt webhook key with the combination of Initialization Vector, My master key and 
   * encrypted data or the webhook key of merchant
   * 
   * @param merchantWebhookKey
   * @return encrypted hex string with format of iv:authTag:ciphertext
   * @throws Exception if the encryption failed
   */
  public static String encryptWebhookSecret(String merchantWebhookKey) throws Exception {
    
    // Generate fresh 12-byte random Initialization Vector
    byte[] iv = new byte[IV_LENGTH_BYTES];
    SECURE_RANDOM.nextBytes(iv);

    // Prepare and setup the encryption machine
    Cipher cipher = Cipher.getInstance(AES_GCM_ALGO);
    GCMParameterSpec spec = new GCMParameterSpec(AUTH_TAG_LENGTH_BITS, iv);
    cipher.init(Cipher.ENCRYPT_MODE, getMasterKey(), spec);

    // Returns ciphertext + 16 byte authTag combined
    byte[] encryptedWithTag = cipher.doFinal(merchantWebhookKey.getBytes(StandardCharsets.UTF_8));

    int tagStart = encryptedWithTag.length - 16;
    byte[] ciphertext = Arrays.copyOfRange(encryptedWithTag, 0, tagStart);
    byte[] authTag = Arrays.copyOfRange(encryptedWithTag, tagStart, encryptedWithTag.length);

    // Format as "iv:authTag:ciphertext" in hex
    return HEX.formatHex(iv) + ":" + HEX.formatHex(authTag) + ":" + HEX.formatHex(ciphertext);
  }


  /**
   * Decrypt the Encrpted webhook secret
   * 
   * Convert the hex character of secret back in to raw bytes.
   * Separate the iv, auth tag and the cipher text.
   * Combine the cipher text and auth tag in one raw byte.
   * 
   * @param encryptedWebhookSecret
   * @return decrypted webhook secret
   * @throws AEADBadTagException if someone tampered with the encryption data
   */
  public static String decryptWebhookSecret(String encryptedWebhookSecret) throws Exception {
    String[] parts = encryptedWebhookSecret.split(":");
    if (parts.length != 3) {
      throw new IllegalArgumentException("Invalid encrypted secret format");
    }

    byte[] iv = HEX.parseHex(parts[0]);
    byte[] authTag = HEX.parseHex(parts[1]);
    byte[] ciphertext = HEX.parseHex(parts[2]);

    // Recombine ciphertext + authTag for GCM decipher
    byte[] encryptedWithTag = new byte[ciphertext.length + authTag.length];
    System.arraycopy(ciphertext, 0, encryptedWithTag, 0, ciphertext.length);
    System.arraycopy(authTag, 0, encryptedWithTag, ciphertext.length, authTag.length);

    Cipher cipher = Cipher.getInstance(AES_GCM_ALGO);
    GCMParameterSpec spec = new GCMParameterSpec(AUTH_TAG_LENGTH_BITS, iv);
    cipher.init(Cipher.DECRYPT_MODE, getMasterKey(), spec);

    byte[] plaintextBytes = cipher.doFinal(encryptedWithTag);
    return new String(plaintextBytes, StandardCharsets.UTF_8);
  }


  // Sign outgoing webhook payload with HMAC-SHA256
  public static String signPayloadHmacSha256(String merchantWebhookKey, String rawPayload) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    SecretKeySpec secretKeySpec = new SecretKeySpec(merchantWebhookKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    mac.init(secretKeySpec);
    byte[] hmacBytes = mac.doFinal(rawPayload.getBytes(StandardCharsets.UTF_8));
    return HEX.formatHex(hmacBytes);
  }

}
