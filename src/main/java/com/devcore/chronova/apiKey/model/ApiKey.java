package com.devcore.chronova.apiKey.model;

import java.time.LocalDateTime;

import com.devcore.chronova.merchant.model.Merchant;
import com.devcore.chronova.shared.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "api_keys")
public class ApiKey extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "merchant_id", nullable = false)
  private Merchant merchant;

  @Column(nullable = false, length = 255)
  private String name;

  @Column(name = "key_hash", nullable = false, unique = true)
  private String keyHash;

  @Column(nullable = false, length = 4)
  private String last4;

  @Column(name = "revoked_at")
  private LocalDateTime revokedAt;

  @Column(name = "last_used_at")
  private LocalDateTime lastUsedAt;

  // Constructor
  public ApiKey(){}

  // Getter & Setter
  public Long getId(){ return id; }

  public Merchant getMerchant(){ return merchant; }
  public void setMerchant(Merchant merchant){ this.merchant = merchant; }

  public String getName(){ return name; }
  public void setName(String name){ this.name = name; }

  public String getKeyHash(){ return keyHash; }
  public void setKeyHash(String keyHash){ this.keyHash = keyHash; }

  public String getLast4(){ return last4; }
  public void setLast4(String last4){ this.last4 = last4; }

  public LocalDateTime getRevokedAt(){ return revokedAt; }
  public void setRevokedAt(LocalDateTime revokedAt){ this.revokedAt = revokedAt; }

  public LocalDateTime getLastUsedAt(){ return lastUsedAt; }
  public void setLastUsedAt(LocalDateTime lastUsedAt){ this.lastUsedAt = lastUsedAt; }

}
