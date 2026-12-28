package com.rajesh.userauth.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.JwtDecoder;
@Configuration
public class SecurityConfig {
  @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, JwtDecoder decoder) throws Exception {
    return http.authorizeHttpRequests(auth -> auth
      .requestMatchers(HttpMethod.GET, "/", "/index.html", "/register.html", "/login.html", "/dashboard.html", "/css/**", "/js/**", "/api/csrf").permitAll()
      .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
      .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
      .anyRequest().denyAll())
      .formLogin(form -> form.disable()).httpBasic(basic -> basic.disable())
      .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.decoder(decoder))).build();
  }
  @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
