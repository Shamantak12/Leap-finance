package com.leapfinance.ticketingsystem.controller;

import com.leapfinance.ticketingsystem.dto.JwtResponse;
import com.leapfinance.ticketingsystem.dto.LoginRequest;
import com.leapfinance.ticketingsystem.dto.MessageResponse;
import com.leapfinance.ticketingsystem.dto.SignupRequest;
import com.leapfinance.ticketingsystem.model.Role;
import com.leapfinance.ticketingsystem.model.User;
import com.leapfinance.ticketingsystem.security.JwtUtils;
import com.leapfinance.ticketingsystem.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    AuthenticationManager authenticationManager;
    
    @Autowired
    UserService userService;
    
    @Autowired
    JwtUtils jwtUtils;
    
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            
            SecurityContextHolder.getContext().setAuthentication(auth);
            String token = jwtUtils.generateJwtToken(auth);
            
            User user = (User) auth.getPrincipal();
            List<String> userRoles = user.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toList());
            
            JwtResponse response = new JwtResponse(token, user.getId(), user.getUsername(), 
                user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole(), userRoles);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid credentials"));
        }
    }
    
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        // Check if username already exists
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Username already taken"));
        }
        
        // Check if email already exists
        if (userService.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Email already in use"));
        }
        
        // Create new user
        User newUser = new User();
        newUser.setUsername(signUpRequest.getUsername());
        newUser.setEmail(signUpRequest.getEmail());
        newUser.setPassword(signUpRequest.getPassword());
        newUser.setFirstName(signUpRequest.getFirstName());
        newUser.setLastName(signUpRequest.getLastName());
        newUser.setRole(signUpRequest.getRole());
        
        userService.createUser(newUser);
        
        return ResponseEntity.ok(new MessageResponse("User registered successfully"));
    }
}
