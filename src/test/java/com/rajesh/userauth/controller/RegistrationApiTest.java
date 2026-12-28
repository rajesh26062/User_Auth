package com.rajesh.userauth.controller;

import com.rajesh.userauth.config.SecurityConfig;
import com.rajesh.userauth.dto.RegistrationResponse;
import com.rajesh.userauth.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import com.rajesh.userauth.service.AuthService;
import com.rajesh.userauth.service.JwtService;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({AuthController.class,CsrfController.class})
@Import(SecurityConfig.class)
class RegistrationApiTest {
  @Autowired MockMvc mvc;
  @MockitoBean RegistrationService registration;
  @MockitoBean AuthService auth;
  @MockitoBean JwtService jwt;
  @MockitoBean JwtDecoder decoder;
  private static final String VALID="{\"fullName\":\"Test Person\",\"email\":\"test@example.invalid\",\"password\":\"synthetic-password\",\"confirmPassword\":\"synthetic-password\"}";

  @Test void acceptsValidRegistration() throws Exception {
    when(registration.register(any())).thenReturn(new RegistrationResponse(1L,"Test Person","test@example.invalid"));
    mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(VALID))
      .andExpect(status().isCreated()).andExpect(jsonPath("$.email").value("test@example.invalid"));
  }

  @Test void rejectsRequestWithoutCsrf() throws Exception {
    mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(VALID))
      .andExpect(status().isForbidden());
    verifyNoInteractions(registration);
  }

  @Test void rejectsInvalidEmail() throws Exception {
    mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
      .content(VALID.replace("test@example.invalid","invalid-email")))
      .andExpect(status().isBadRequest());
    verifyNoInteractions(registration);
  }
}
