package com.rajesh.userauth.entity;
import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
@Entity @Table(name="users")
public class User {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(name="full_name",nullable=false,length=100) private String fullName;
  @Column(nullable=false,unique=true,length=254) private String email;
  @Column(name="password_hash",nullable=false) private String passwordHash;
  @CreationTimestamp @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
  @UpdateTimestamp @Column(name="updated_at",nullable=false) private Instant updatedAt;
  protected User() {}
  public User(String fullName,String email,String passwordHash) { this.fullName=fullName;this.email=email;this.passwordHash=passwordHash; }
  public Long getId(){return id;} public String getFullName(){return fullName;}
  public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
}
