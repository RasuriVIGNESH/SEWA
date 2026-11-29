package com.vig.sewa.identity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager; private final JwtService jwt;
    public AuthController(AuthenticationManager authenticationManager, JwtService jwt) { this.authenticationManager=authenticationManager; this.jwt=jwt; }
    @PostMapping("/login") LoginResponse login(@Valid @RequestBody LoginRequest request) { authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(),request.password())); return new LoginResponse(jwt.issue(request.email().trim().toLowerCase())); }
    public record LoginRequest(@Email @NotBlank String email,@NotBlank String password) {}
    public record LoginResponse(String token) {}
}
