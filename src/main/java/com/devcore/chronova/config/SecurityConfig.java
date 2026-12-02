package com.devcore.chronova.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.devcore.chronova.apiKey.service.ApiKeyService;
import com.devcore.chronova.config.filter.ApiKeyFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  public PasswordEncoder passwordEncoder(){
    return new BCryptPasswordEncoder();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:8080"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true); // critical — allows the session cookie to be sent cross-origin

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }

  @Bean @Order(1)
  public SecurityFilterChain apiChain(HttpSecurity http, ApiKeyService apiKeyService) throws Exception {
    http.securityMatcher("/api/**")
      .csrf(csrf -> csrf.disable())
      .cors(cors -> cors.disable())
      .formLogin(form -> form.disable())
      .httpBasic(httpBasic -> httpBasic.disable())
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .addFilterBefore(new ApiKeyFilter(apiKeyService), AuthorizationFilter.class)
      .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());

    return http.build();
  }

  @Bean @Order(2)
  public SecurityFilterChain checkoutChain(HttpSecurity http) throws Exception {
    http.securityMatcher("/checkout/**")
      .csrf(csrf -> csrf.disable())
      .formLogin(form -> form.disable())
      .httpBasic(basic -> basic.disable())
      .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(a -> a.anyRequest().permitAll());
    return http.build();
  }

  @Bean @Order(3)
  SecurityFilterChain dashboardChain(HttpSecurity http) throws Exception {
    http.securityMatcher("/dashboard/**")
      .cors(Customizer.withDefaults())
      // login, session or JWT rules here
      ;
    return http.build();
  }

}
