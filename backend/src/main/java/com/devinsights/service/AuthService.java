package com.devinsights.service;

import com.devinsights.dto.AuthResponse;
import com.devinsights.dto.LoginRequest;
import com.devinsights.dto.RegisterRequest;
import com.devinsights.entity.Developer;
import com.devinsights.entity.Role;
import com.devinsights.entity.User;
import com.devinsights.repository.DeveloperRepository;
import com.devinsights.repository.UserRepository;
import com.devinsights.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }

        Role userRole = Role.valueOf(request.getRole().toUpperCase());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .build();

        userRepository.save(user);

        Long developerId = null;

        // Auto-provision developer profile if the role is DEVELOPER
        if (userRole == Role.DEVELOPER) {
            Developer developer = Developer.builder()
                    .name(user.getUsername())
                    .email(user.getEmail())
                    .team("Alpha Team") // Default team
                    .role("Software Engineer") // Default developer role
                    .createdAt(LocalDateTime.now())
                    .build();
            developer = developerRepository.save(developer);
            developerId = developer.getId();
        }

        // Authenticate new user automatically
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .developerId(developerId)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long developerId = null;
        if (user.getRole() == Role.DEVELOPER) {
            // Find corresponding developer by email
            developerId = developerRepository.findAll().stream()
                    .filter(d -> d.getEmail().equalsIgnoreCase(user.getEmail()))
                    .map(Developer::getId)
                    .findFirst()
                    .orElse(null);
        }

        return AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .developerId(developerId)
                .build();
    }
}
