package com.rajesh.userauth.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="auth_sessions")
public class AuthSession {
  @Id @Column(length=36) private String id;
  @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
  @Column(name="refresh_token_hash",nullable=false,length=64) private String refreshTokenHash;
  @Column(name="expires_at",nullable=false) private Instant expiresAt;
  @Column(name="revoked_at") private Instant revokedAt;
  @Column(name="created_at",nullable=false,insertable=false,updatable=false) private Instant createdAt;
  protected AuthSession() {}
  public AuthSession(User user,Instant expiresAt){this.id=UUID.randomUUID().toString();this.user=user;this.expiresAt=expiresAt;this.refreshTokenHash="0".repeat(64);}
  public String getId(){return id;} public User getUser(){return user;}
  public String getRefreshTokenHash(){return refreshTokenHash;} public void setRefreshTokenHash(String hash){refreshTokenHash=hash;}
  public Instant getExpiresAt(){return expiresAt;} public Instant getRevokedAt(){return revokedAt;}
  public void revoke(Instant when){revokedAt=when;}
}
