package com.rajesh.userauth.controller;
import com.rajesh.userauth.dto.RegistrationResponse;
import com.rajesh.userauth.service.AuthService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
@RestController @RequestMapping("/api/users")
public class ProfileController {
  private final AuthService auth;
  public ProfileController(AuthService auth){this.auth=auth;}
  @GetMapping("/me") public ResponseEntity<RegistrationResponse> me(@AuthenticationPrincipal Jwt token){
    return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auth.profile(token));
  }
}
