package com.rajesh.userauth.service;

import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final JwtEncoder encoder;
  private final JwtDecoder decoder;
  private final long accessSeconds;
  private final long refreshSeconds;
  public JwtService(JwtEncoder encoder,JwtDecoder decoder,
      @Value("${app.jwt.access-seconds}") long accessSeconds,
      @Value("${app.jwt.refresh-seconds}") long refreshSeconds){
    if(accessSeconds<1||refreshSeconds<1) throw new IllegalStateException("JWT lifetimes must be positive");
    this.encoder=encoder;this.decoder=decoder;this.accessSeconds=accessSeconds;this.refreshSeconds=refreshSeconds;
  }
  public long accessSeconds(){return accessSeconds;}
  public long refreshSeconds(){return refreshSeconds;}
  public String issueAccess(Long userId,String sessionId){return issue("access",userId,sessionId,accessSeconds);}
  public String issueRefresh(Long userId,String sessionId){return issue("refresh",userId,sessionId,refreshSeconds);}
  private String issue(String type,Long userId,String sessionId,long seconds){
    Instant now=Instant.now();
    JwtClaimsSet claims=JwtClaimsSet.builder().issuer("user-auth").subject(userId.toString())
      .issuedAt(now).expiresAt(now.plusSeconds(seconds)).id(UUID.randomUUID().toString())
      .claim("typ",type).claim("sid",sessionId).build();
    return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
  }
  public Jwt decodeRefresh(String token){
    try{
      Jwt jwt=decoder.decode(token);
      if(!"refresh".equals(jwt.getClaimAsString("typ"))||jwt.getClaimAsString("sid")==null) throw new InvalidTokenException();
      return jwt;
    }catch(JwtException|IllegalArgumentException ex){throw new InvalidTokenException();}
  }
  public static class InvalidTokenException extends RuntimeException {}
}
