package com.devcore.chronova.user.model;

import java.time.LocalDateTime;

import com.devcore.chronova.shared.BaseEntity;
import com.devcore.chronova.user.enums.UserStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 255)
  private String name;

  @Column(nullable = false, unique = true, length = 255)
  private String email;

  @Column(name = "email_verified_at")
  private LocalDateTime emailVerifiedAt;

  @Column(nullable = false)
  private String password;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private UserStatus status = UserStatus.PENDING;

  // Constructor
  public User(){}

  // Getter & Setter
  public Long getId(){ return id; }

  public String getName(){ return name; }
  public void setName(String name){ this.name = name; }

  public String getEmail(){ return email; }
  public void setEmail(String email){ this.email = email; }

  public LocalDateTime getEmailVerifiedAt(){ return emailVerifiedAt; }
  public void setEmailVerifiedAt(LocalDateTime emailVerifiedAt){ this.emailVerifiedAt = emailVerifiedAt; }
  
  public String getPassword(){ return password; }
  public void setPassword(String password){ this.password = password; }

  public UserStatus getStatus(){ return status; }
  public void setStatus(UserStatus status){ this.status = status; }
}
