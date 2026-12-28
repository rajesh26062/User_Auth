package com.rajesh.userauth.service;
import com.rajesh.userauth.dto.*;
import com.rajesh.userauth.entity.User;
import com.rajesh.userauth.repository.UserRepository;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class RegistrationService {
  private final UserRepository users; private final PasswordEncoder encoder;
  public RegistrationService(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
  @Transactional public RegistrationResponse register(RegistrationRequest request){
    String name=request.fullName().trim();
    String email=request.email().trim().toLowerCase(Locale.ROOT);
    if(name.isEmpty()) throw new IllegalArgumentException("Name is required");
    if(request.password().getBytes(StandardCharsets.UTF_8).length>72) throw new IllegalArgumentException("Password must be at most 72 UTF-8 bytes");
    if(!request.password().equals(request.confirmPassword())) throw new IllegalArgumentException("Passwords do not match");
    if(users.existsByEmail(email)) throw new DuplicateEmailException();
    try {
      User saved=users.saveAndFlush(new User(name,email,encoder.encode(request.password())));
      return new RegistrationResponse(saved.getId(),saved.getFullName(),saved.getEmail());
    } catch(DataIntegrityViolationException ex){throw new DuplicateEmailException();}
  }
  public static class DuplicateEmailException extends RuntimeException {}
}
