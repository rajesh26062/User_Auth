package com.rajesh.userauth.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rajesh.userauth.dto.RegistrationRequest;
import com.rajesh.userauth.repository.AuthSessionRepository;
import com.rajesh.userauth.service.RegistrationService;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class AuthenticationFlowTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired RegistrationService registration;
  @Autowired AuthSessionRepository sessions;
  @Autowired JwtDecoder decoder;
  @Autowired JwtEncoder encoder;
  String email; String password;

  @BeforeEach void user(){
    email="qa-"+UUID.randomUUID()+"@example.invalid";
    password="synthetic-"+UUID.randomUUID();
    registration.register(new RegistrationRequest("Synthetic Test User",email,password,password));
  }
  private MvcResult login(String identifier,String supplied) throws Exception {
    return mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
      .content(json.writeValueAsString(Map.of("email",identifier,"password",supplied)))).andReturn();
  }
  private String access(MvcResult result) throws Exception{return json.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();}
  private String refresh(MvcResult result){
    String header=result.getResponse().getHeader("Set-Cookie");
    assertNotNull(header);return header.substring("refresh_token=".length(),header.indexOf(';'));
  }
  private Cookie cookie(String token){return new Cookie("refresh_token",token);}

  @Test void loginAndOwnProfile() throws Exception {
    MvcResult result=login(email,password);
    assertEquals(200,result.getResponse().getStatus());
    assertTrue(result.getResponse().getHeader("Set-Cookie").contains("HttpOnly"));
    assertTrue(result.getResponse().getHeader("Set-Cookie").contains("SameSite=Strict"));
    String token=access(result);
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+token))
      .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email))
      .andExpect(jsonPath("$.passwordHash").doesNotExist());
    var session=sessions.findById(decoder.decode(token).getClaimAsString("sid")).orElseThrow();
    assertNotEquals(refresh(result),session.getRefreshTokenHash());
  }
  @Test void invalidLoginUsesGenericError() throws Exception {
    MvcResult wrongPassword=login(email,"incorrect-"+UUID.randomUUID());
    MvcResult unknownEmail=login("absent@example.invalid",password);
    assertEquals(401,wrongPassword.getResponse().getStatus());
    assertEquals(401,unknownEmail.getResponse().getStatus());
    assertEquals(wrongPassword.getResponse().getContentAsString(),unknownEmail.getResponse().getContentAsString());
    assertEquals("{\"error\":\"Invalid email or password\"}",wrongPassword.getResponse().getContentAsString());
  }
  @Test void malformedLoginPayloadReturnsValidationError() throws Exception {
    mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
        .content(json.writeValueAsString(Map.of("email",email))))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.error").exists());
  }
  @Test void protectedApiRejectsMissingAndInvalidTokens() throws Exception {
    mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/users/me").header("Authorization","Bearer invalid"))
      .andExpect(status().isUnauthorized());
  }
  @Test void refreshRotatesAndReuseRevokesSession() throws Exception {
    MvcResult signedIn=login(email,password);String oldRefresh=refresh(signedIn);
    MvcResult renewed=mvc.perform(post("/api/auth/refresh").with(csrf()).cookie(cookie(oldRefresh)))
      .andExpect(status().isOk()).andReturn();
    assertNotEquals(oldRefresh,refresh(renewed));
    mvc.perform(post("/api/auth/refresh").with(csrf()).cookie(cookie(oldRefresh))).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+access(renewed)))
      .andExpect(status().isUnauthorized());
  }
  @Test void logoutRevokesOldAccessAndRefresh() throws Exception {
    MvcResult signedIn=login(email,password);
    mvc.perform(post("/api/auth/logout").with(csrf()).cookie(cookie(refresh(signedIn))))
      .andExpect(status().isNoContent()).andExpect(header().string("Set-Cookie",org.hamcrest.Matchers.containsString("Max-Age=0")));
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+access(signedIn)))
      .andExpect(status().isUnauthorized());
    mvc.perform(post("/api/auth/refresh").with(csrf()).cookie(cookie(refresh(signedIn))))
      .andExpect(status().isUnauthorized());
  }
  @Test void csrfRequiredForLoginRefreshAndLogout() throws Exception {
    mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
      .content(json.writeValueAsString(Map.of("email",email,"password",password))))
      .andExpect(status().isForbidden());
    mvc.perform(post("/api/auth/refresh")).andExpect(status().isForbidden());
    mvc.perform(post("/api/auth/logout")).andExpect(status().isForbidden());
  }
  @Test void expiredAccessAndRefreshAreRejected() throws Exception {
    MvcResult signedIn=login(email,password);
    Jwt good=decoder.decode(access(signedIn));Instant now=Instant.now();
    var claims=JwtClaimsSet.builder().issuer("user-auth").subject(good.getSubject())
      .issuedAt(now.minusSeconds(120)).expiresAt(now.minusSeconds(60))
      .claim("typ","access").claim("sid",good.getClaimAsString("sid")).build();
    String expired=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+expired)).andExpect(status().isUnauthorized());
    var refreshClaims=JwtClaimsSet.builder().issuer("user-auth").subject(good.getSubject())
      .issuedAt(now.minusSeconds(120)).expiresAt(now.minusSeconds(60))
      .claim("typ","refresh").claim("sid",good.getClaimAsString("sid")).build();
    String expiredRefresh=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),refreshClaims)).getTokenValue();
    mvc.perform(post("/api/auth/refresh").with(csrf()).cookie(cookie(expiredRefresh))).andExpect(status().isUnauthorized());
  }
  @Test void accountsSeeOnlyTheirOwnProfile() throws Exception {
    String other="qa-"+UUID.randomUUID()+"@example.invalid";
    registration.register(new RegistrationRequest("Other Synthetic User",other,password,password));
    String first=access(login(email,password));String second=access(login(other,password));
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+first)).andExpect(jsonPath("$.email").value(email));
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+second)).andExpect(jsonPath("$.email").value(other));
  }
  @Test void tokenTypesCannotBeSwapped() throws Exception {
    MvcResult signedIn=login(email,password);
    mvc.perform(post("/api/auth/refresh").with(csrf()).cookie(cookie(access(signedIn))))
      .andExpect(status().isUnauthorized());
    mvc.perform(get("/api/users/me").header("Authorization","Bearer "+refresh(signedIn)))
      .andExpect(status().isUnauthorized());
  }
}
