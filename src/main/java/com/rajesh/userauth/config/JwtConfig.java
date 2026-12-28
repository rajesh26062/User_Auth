package com.rajesh.userauth.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class JwtConfig {
  @Bean
  SecretKeySpec jwtKey(@Value("${app.jwt.secret}") String encoded) {
    byte[] key;
    try { key=Base64.getDecoder().decode(encoded); }
    catch (IllegalArgumentException ex) { throw new IllegalStateException("JWT_SECRET must be Base64 encoded",ex); }
    if(key.length<32) throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes");
    return new SecretKeySpec(key,"HmacSHA256");
  }
  @Bean JwtEncoder jwtEncoder(SecretKeySpec key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
  @Bean JwtDecoder jwtDecoder(SecretKeySpec key){
    NimbusJwtDecoder decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("user-auth"));
    return decoder;
  }
}
