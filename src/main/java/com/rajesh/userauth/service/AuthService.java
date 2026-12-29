package com.rajesh.userauth.service;

import com.rajesh.userauth.dto.*;
import com.rajesh.userauth.entity.*;
import com.rajesh.userauth.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository users; private final AuthSessionRepository sessions;
  private final PasswordEncoder passwords; private final JwtService jwt;
  private final String dummyHash;
  public AuthService(UserRepository users,AuthSessionRepository sessions,PasswordEncoder passwords,JwtService jwt){
    this.users=users;this.sessions=sessions;this.passwords=passwords;this.jwt=jwt;
    this.dummyHash=passwords.encode(UUID.randomUUID().toString());
  }
  @Transactional
  public Tokens login(LoginRequest request){
    String email=request.email().trim().toLowerCase(Locale.ROOT);
    if(request.password().getBytes(StandardCharsets.UTF_8).length>72) throw new InvalidCredentialsException();
    User user=users.findByEmail(email).orElse(null);
    if(!passwords.matches(request.password(),user==null?dummyHash:user.getPasswordHash())||user==null) throw new InvalidCredentialsException();
    AuthSession session=new AuthSession(user,Instant.now().plusSeconds(jwt.refreshSeconds()));
    String refresh=jwt.issueRefresh(user.getId(),session.getId());
    session.setRefreshTokenHash(hash(refresh));sessions.save(session);
    return new Tokens(jwt.issueAccess(user.getId(),session.getId()),refresh);
  }
  @Transactional(noRollbackFor=JwtService.InvalidTokenException.class)
  public Tokens refresh(String token){
    Jwt decoded=jwt.decodeRefresh(token);
    AuthSession session=sessions.findForUpdate(decoded.getClaimAsString("sid")).orElseThrow(JwtService.InvalidTokenException::new);
    Instant now=Instant.now();
    if(session.getRevokedAt()!=null||!session.getExpiresAt().isAfter(now)||!session.getUser().getId().toString().equals(decoded.getSubject())) throw new JwtService.InvalidTokenException();
    if(!MessageDigest.isEqual(session.getRefreshTokenHash().getBytes(StandardCharsets.US_ASCII),hash(token).getBytes(StandardCharsets.US_ASCII))){
      session.revoke(now);throw new JwtService.InvalidTokenException();
    }
    String next=jwt.issueRefresh(session.getUser().getId(),session.getId());
    session.setRefreshTokenHash(hash(next));
    return new Tokens(jwt.issueAccess(session.getUser().getId(),session.getId()),next);
  }
  @Transactional
  public void logout(String token){
    if(token==null||token.isBlank()) return;
    try{
      Jwt decoded=jwt.decodeRefresh(token);
      sessions.findForUpdate(decoded.getClaimAsString("sid")).ifPresent(session -> {
        if(MessageDigest.isEqual(session.getRefreshTokenHash().getBytes(StandardCharsets.US_ASCII),hash(token).getBytes(StandardCharsets.US_ASCII))) session.revoke(Instant.now());
      });
    }catch(JwtService.InvalidTokenException ignored) { /* Logout also clears an invalid browser cookie. */ }
  }
  @Transactional(readOnly=true)
  public RegistrationResponse profile(Jwt token){
    if(token==null||!"access".equals(token.getClaimAsString("typ"))||token.getClaimAsString("sid")==null) throw new JwtService.InvalidTokenException();
    AuthSession session=sessions.findById(token.getClaimAsString("sid")).orElseThrow(JwtService.InvalidTokenException::new);
    if(session.getRevokedAt()!=null||!session.getExpiresAt().isAfter(Instant.now())||!session.getUser().getId().toString().equals(token.getSubject())) throw new JwtService.InvalidTokenException();
    User user=session.getUser();
    return new RegistrationResponse(user.getId(),user.getFullName(),user.getEmail());
  }
  private String hash(String token){
    try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));}
    catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
  }
  public record Tokens(String access,String refresh){}
  public static class InvalidCredentialsException extends RuntimeException {}
}
