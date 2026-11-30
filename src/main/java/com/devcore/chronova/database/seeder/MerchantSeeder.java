package com.devcore.chronova.database.seeder;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.chronova.apiKey.model.ApiKey;
import com.devcore.chronova.apiKey.repository.ApiKeyRepository;
import com.devcore.chronova.merchant.model.Merchant;
import com.devcore.chronova.merchant.repository.MerchantRepository;
import com.devcore.chronova.shared.ApiKeyGenerator;
import com.devcore.chronova.user.enums.UserStatus;
import com.devcore.chronova.user.model.User;
import com.devcore.chronova.user.repository.UserRepository;
import com.devcore.chronova.webhook.WebhookSecret;

@Component
public class MerchantSeeder implements CommandLineRunner {

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private MerchantRepository merchantRepository;

  @Autowired
  private ApiKeyRepository apiKeyRepository;

  @Override
  @Transactional
  public void run(String... args) throws Exception {
    if (userRepository.count() == 0) {
      loadSeedData();
    }
  }

  private void loadSeedData() {
      
    // User
    User user = new User();
    user.setName("chronova");
    user.setEmail("chronova@email.com");
    user.setEmailVerifiedAt(Instant.now());
    user.setPassword(passwordEncoder.encode("password"));
    user.setStatus(UserStatus.ACTIVE);

    userRepository.save(user);

    // Create merchant account
    Merchant merchant = new Merchant();
    String webhookSecret = WebhookSecret.generateMerchantWebhookKey();
    String encryptWebhookSecret = null;
    try {
      encryptWebhookSecret = WebhookSecret.encryptWebhookSecret(webhookSecret);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
    merchant.setUser(user);
    merchant.setName("kartify_store");
    merchant.setWebhookSecret(encryptWebhookSecret);
    
    merchantRepository.save(merchant);

    // Create api key
    ApiKey apiKey = new ApiKey();
    String keyHash = "sk_" + ApiKeyGenerator.generateKey();
    System.out.println(keyHash);
    apiKey.setMerchant(merchant);
    apiKey.setName("my_api_key");
    apiKey.setKeyHash(ApiKeyGenerator.sha256(keyHash));
    apiKey.setLast4(keyHash.substring(keyHash.length() - 4));

    apiKeyRepository.save(apiKey);

    System.out.println("Database successfully seeded");
  }

}
