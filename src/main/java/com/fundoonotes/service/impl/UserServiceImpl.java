package com.fundoonotes.service.impl;

import com.fundoonotes.dto.request.LoginRequestDto;
import com.fundoonotes.dto.request.UserRegisterRequestDto;
import com.fundoonotes.dto.response.LoginResponseDto;
import com.fundoonotes.dto.response.UserResponseDto;
import com.fundoonotes.entity.User;
import com.fundoonotes.exception.InvalidCredentialsException;
import com.fundoonotes.exception.UserAlreadyExistsException;
import com.fundoonotes.exception.UserNotFoundException;
import com.fundoonotes.repository.UserRepository;
import com.fundoonotes.service.UserService;
import com.fundoonotes.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtil tokenUtil;

    @Override
    public UserResponseDto register(UserRegisterRequestDto requestDto) {
        String email = normalize(requestDto.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        User user = new User();
        user.setFirstName(requestDto.getFirstName().trim());
        user.setLastName(requestDto.getLastName() == null ? null : requestDto.getLastName().trim());
        user.setEmail(email);
        // Encode the password before storing it
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        User savedUser = userRepository.save(user);
        log.info("User registered with id {}", savedUser.getId());
        return mapToUserResponse(savedUser);
    }

    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userRepository.findByEmail(normalize(requestDto.getEmail()))
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        // Compare the typed password with the stored hash
        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            log.warn("Wrong password for user {}", user.getId());
            throw new InvalidCredentialsException("Invalid credentials");
        }
        String token = tokenUtil.generateToken(user.getId());
        log.info("User {} logged in", user.getId());
        return new LoginResponseDto(token, "Login successful", user.getEmail(), user.getFirstName());
    }

    @Override
    public UserResponseDto getProfile(Long userId) {
        return userRepository.findById(userId)
                .map(this::mapToUserResponse)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }

    private UserResponseDto mapToUserResponse(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .verified(user.isVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
