package com.rajesh.userauth.controller;
import com.rajesh.userauth.dto.*;
import com.rajesh.userauth.service.RegistrationService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;
import com.rajesh.userauth.service.AuthService;
import com.rajesh.userauth.service.JwtService;
@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final RegistrationService registration;
  private final AuthService auth;
  private final JwtService jwt;
  public AuthController(RegistrationService registration,AuthService auth,JwtService jwt){this.registration=registration;this.auth=auth;this.jwt=jwt;}
  @PostMapping("/register") public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegistrationRequest request){
    RegistrationResponse result=registration.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(result);
  }
  @PostMapping("/login") public ResponseEntity<AccessResponse> login(@Valid @RequestBody LoginRequest request,HttpServletRequest servlet){
    return access(auth.login(request),servlet);
  }
  @PostMapping("/refresh") public ResponseEntity<AccessResponse> refresh(@CookieValue(value="refresh_token",required=false) String token,HttpServletRequest servlet){
    if(token==null||token.isBlank()) throw new JwtService.InvalidTokenException();
    return access(auth.refresh(token),servlet);
  }
  @PostMapping("/logout") public ResponseEntity<Void> logout(@CookieValue(value="refresh_token",required=false) String token,HttpServletRequest servlet){
    auth.logout(token);
    return ResponseEntity.noContent().header("Set-Cookie",cookie("",0,servlet).toString()).cacheControl(CacheControl.noStore()).build();
  }
  private ResponseEntity<AccessResponse> access(AuthService.Tokens tokens,HttpServletRequest servlet){
    return ResponseEntity.ok().header("Set-Cookie",cookie(tokens.refresh(),jwt.refreshSeconds(),servlet).toString())
      .cacheControl(CacheControl.noStore()).body(new AccessResponse(tokens.access(),jwt.accessSeconds()));
  }
  private ResponseCookie cookie(String value,long seconds,HttpServletRequest servlet){
    return ResponseCookie.from("refresh_token",value).httpOnly(true).secure(servlet.isSecure())
      .sameSite("Strict").path("/api/auth").maxAge(Duration.ofSeconds(seconds)).build();
  }
}
