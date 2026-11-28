package com.devcore.chronova.merchant.model;

import com.devcore.chronova.shared.BaseEntity;
import com.devcore.chronova.user.model.User;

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
@Table(name = "merchants")
public class Merchant extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false, length = 255)
  private String name;

  @Column(name = "webhook_url", length = 255)
  private String webhookUrl;

  @Column(name = "webhook_secret", nullable = false, length = 255)
  private String webhookSecret;

  // Constructor
  public Merchant(){}

  // Getter & Setter
  public Long getId(){ return id; }

  public User getUser(){ return user; }
  public void setUser(User user){ this.user = user; }

  public String getName(){ return name; }
  public void setName(String name){ this.name = name; }

  public String getWebhookUrl(){ return webhookUrl; }
  public void setWebhookUrl(String webhookUrl){ this.webhookUrl = webhookUrl; }

  public String getWebhookSecret(){ return webhookSecret; }
  public void setWebhookSecret(String webhookSecret){ this.webhookSecret = webhookSecret; }

}
