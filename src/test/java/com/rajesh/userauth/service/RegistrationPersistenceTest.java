package com.rajesh.userauth.service;

import com.rajesh.userauth.dto.RegistrationRequest;
import com.rajesh.userauth.entity.User;
import com.rajesh.userauth.repository.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RegistrationPersistenceTest {
  @Autowired RegistrationService registration;
  @Autowired UserRepository users;
  @Autowired PasswordEncoder encoder;

  @Test void savesNormalizedEmailAndHashedPasswordInIsolatedDatabase() {
    String email="qa-"+UUID.randomUUID()+"@example.invalid";
    String password="synthetic-password-for-isolated-test";
    var result=registration.register(new RegistrationRequest(" Synthetic User ",email.toUpperCase(),password,password));
    User saved=users.findById(result.id()).orElseThrow();
    assertEquals(email,saved.getEmail());
    assertEquals("Synthetic User",saved.getFullName());
    assertNotEquals(password,saved.getPasswordHash());
    assertTrue(encoder.matches(password,saved.getPasswordHash()));
  }
}
