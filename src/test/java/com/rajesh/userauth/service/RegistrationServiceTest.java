package com.rajesh.userauth.service;

import com.rajesh.userauth.dto.RegistrationRequest;
import com.rajesh.userauth.entity.User;
import com.rajesh.userauth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegistrationServiceTest {
  private final UserRepository users=mock(UserRepository.class);
  private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
  private final RegistrationService service=new RegistrationService(users,encoder);

  @Test void rejectsMismatchedPasswordsBeforeWriting(){
    var request=new RegistrationRequest("Test Person","test@example.invalid","synthetic-password","different-password");
    assertThrows(IllegalArgumentException.class,()->service.register(request));
    verifyNoInteractions(users);
  }

  @Test void rejectsDuplicateEmail(){
    when(users.existsByEmail("test@example.invalid")).thenReturn(true);
    var request=new RegistrationRequest("Test Person","TEST@example.invalid","synthetic-password","synthetic-password");
    assertThrows(RegistrationService.DuplicateEmailException.class,()->service.register(request));
    verify(users,never()).saveAndFlush(any());
  }

  @Test void hashesPasswordAndNormalizesEmail(){
    when(users.saveAndFlush(any(User.class))).thenAnswer(invocation->invocation.getArgument(0));
    var request=new RegistrationRequest(" Test Person ","TEST@example.invalid","synthetic-password","synthetic-password");
    var result=service.register(request);
    var captured=org.mockito.ArgumentCaptor.forClass(User.class);
    verify(users).saveAndFlush(captured.capture());
    assertEquals("test@example.invalid",result.email());
    assertEquals("Test Person",result.fullName());
    assertNotEquals(request.password(),captured.getValue().getPasswordHash());
    assertTrue(encoder.matches(request.password(),captured.getValue().getPasswordHash()));
  }
  @Test void rejectsPasswordBeyondBcryptByteLimit(){
    String tooLong="é".repeat(37);
    var request=new RegistrationRequest("Test Person","test@example.invalid",tooLong,tooLong);
    assertThrows(IllegalArgumentException.class,()->service.register(request));
    verifyNoInteractions(users);
  }
}
