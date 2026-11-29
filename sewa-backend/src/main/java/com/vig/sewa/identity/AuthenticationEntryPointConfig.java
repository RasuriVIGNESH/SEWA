package com.vig.sewa.identity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vig.sewa.shared.error.ApiError;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.*;
import org.springframework.security.web.AuthenticationEntryPoint;
import java.time.Instant;
import java.util.Map;

@Configuration
public class AuthenticationEntryPointConfig {
    @Bean AuthenticationEntryPoint authenticationEntryPoint(ObjectMapper mapper) { return (request,response,ex) -> { response.setStatus(401); response.setContentType("application/json"); mapper.writeValue(response.getOutputStream(), new ApiError(Instant.now(),401,"UNAUTHORIZED","Authentication is required",request.getRequestURI(),Map.of())); }; }
}
