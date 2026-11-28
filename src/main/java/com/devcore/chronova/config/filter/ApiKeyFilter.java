package com.devcore.chronova.config.filter;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.devcore.chronova.apiKey.model.ApiKey;
import com.devcore.chronova.apiKey.service.ApiKeyService;
import com.devcore.chronova.shared.ApiKeyGenerator;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

  private final ApiKeyService apiKeyService;

  public ApiKeyFilter(ApiKeyService apiKeyService){
    this.apiKeyService = apiKeyService;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    
    String key = request.getHeader("X-API-KEY");

    if (key == null || key.isBlank()) {
      unauthorized(response, "Missing API key");
      return;
    }

    ApiKey client = apiKeyService.authenticate(ApiKeyGenerator.sha256(key));

    if(client == null){
      unauthorized(response, "Invalid API key");
      return;
    }

    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
      client.getMerchant().getId(), 
      null, 
      List.of()
    );

    SecurityContextHolder.getContext().setAuthentication(authentication);

    filterChain.doFilter(request, response);
  }


  private void unauthorized(HttpServletResponse response, String message) throws IOException{
    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.setContentType("application/json");
    response.getWriter().write("{\"error\":\"" + message + "\"}");
  }

}
