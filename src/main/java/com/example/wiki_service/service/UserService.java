package com.example.wiki_service.service;

import com.example.wiki_service.dto.AuthResponse;
import com.example.wiki_service.dto.LoginRequest;
import com.example.wiki_service.dto.RegisterRequest;
import com.example.wiki_service.entity.Role;
import com.example.wiki_service.entity.User;
import com.example.wiki_service.exception.EmailAlreadyExistsException;
import com.example.wiki_service.exception.InvalidCredentialsException;
import com.example.wiki_service.repository.UserRepository;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    // argon2id — saltLength=16, hashLength=32, parallelism=1, memory=16MB, iterations=2
    private final Argon2PasswordEncoder passwordEncoder =
            Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setDisplayName(request.getDisplayName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.VIEWER);  // default role

        User saved = userRepository.save(user);

        return new AuthResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getDisplayName(),
                saved.getRole(),
                "ลงทะเบียนสำเร็จ"
        );
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isActive()) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                "เข้าสู่ระบบสำเร็จ"
        );
    }
}

