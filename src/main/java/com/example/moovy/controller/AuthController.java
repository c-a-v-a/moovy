package com.example.moovy.controller;

import com.example.moovy.dto.AuthResponse;
import com.example.moovy.dto.LoginRequest;
import com.example.moovy.dto.RegisterRequest;
import com.example.moovy.model.Role;
import com.example.moovy.model.User;
import com.example.moovy.repository.UserRepository;
import com.example.moovy.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;

  public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtUtil = jwtUtil;
  }

  @PostMapping("/register")
  public ResponseEntity<String> register(@RequestBody RegisterRequest req) {

    User user = new User();
    user.setUsername(req.getUsername());
    user.setPassword(passwordEncoder.encode(req.getPassword()));
    user.setEmail(req.getEmail());
    user.setRole(Role.valueOf(req.getRole()));

    userRepository.save(user);

    return ResponseEntity.ok("User registered");
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login (@RequestBody LoginRequest req) {
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

    User user = userRepository.findByUsername(req.getUsername()).orElseThrow();
    String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

    return ResponseEntity.ok(new AuthResponse(token));
  }
}
