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
import com.fundoonotes.cache.KeyValueStore;
import com.fundoonotes.dto.request.ResetPasswordRequestDto;
import com.fundoonotes.dto.response.MessageResponseDto;
import com.fundoonotes.exception.BadRequestException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import com.fundoonotes.messaging.EmailEvent;
import com.fundoonotes.messaging.NotificationProducer;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String VERIFY_PREFIX = "verify:";
    private static final String OTP_PREFIX = "reset-otp:";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtil tokenUtil;
    private final KeyValueStore keyValueStore;
    private final NotificationProducer notificationProducer;

    @Value("${fundoo.app-url}")
    private String appUrl;

    @Value("${fundoo.otp-expiry-minutes}")
    private long otpExpiryMinutes;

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

        // Verification link that stays valid for 24 hours
        String verificationToken = UUID.randomUUID().toString();
        keyValueStore.save(VERIFY_PREFIX + verificationToken, String.valueOf(savedUser.getId()), Duration.ofHours(24));
        String link = appUrl + "/api/users/verify?token=" + verificationToken;
        // Sent in the background through the JMS queue
        notificationProducer.sendEmail(new EmailEvent(email, "Verify your Fundoo Notes account",
                "Hi " + savedUser.getFirstName() + ",\nOpen this link to verify your account: " + link));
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

    @Override
    public MessageResponseDto verifyAccount(String verificationToken) {
        String userId = keyValueStore.get(VERIFY_PREFIX + verificationToken)
                .orElseThrow(() -> new BadRequestException("Verification link is invalid or has expired"));
        User user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setVerified(true);
        userRepository.save(user);
        keyValueStore.delete(VERIFY_PREFIX + verificationToken);
        log.info("User {} verified the account", user.getId());
        return new MessageResponseDto("Account verified successfully");
    }

    @Override
    public MessageResponseDto forgotPassword(String email) {
        User user = userRepository.findByEmail(normalize(email))
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        // 6 digit OTP kept for a few minutes only
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        keyValueStore.save(OTP_PREFIX + user.getEmail(), otp, Duration.ofMinutes(otpExpiryMinutes));
        notificationProducer.sendEmail(new EmailEvent(user.getEmail(), "Fundoo Notes password reset",
                "Your OTP is " + otp + ". It is valid for " + otpExpiryMinutes + " minutes."));
        return new MessageResponseDto("OTP sent to your email");
    }

    @Override
    public MessageResponseDto resetPassword(ResetPasswordRequestDto requestDto) {
        String email = normalize(requestDto.getEmail());
        String savedOtp = keyValueStore.get(OTP_PREFIX + email).orElse(null);
        if (savedOtp == null || !savedOtp.equals(requestDto.getOtp())) {
            throw new BadRequestException("Invalid or expired OTP");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setPassword(passwordEncoder.encode(requestDto.getNewPassword()));
        userRepository.save(user);
        // An OTP works only once
        keyValueStore.delete(OTP_PREFIX + email);
        log.info("User {} reset the password", user.getId());
        return new MessageResponseDto("Password reset successfully");
    }

    @Override
    public MessageResponseDto logout(String authorizationHeader) {
        Long userId = tokenUtil.getUserId(authorizationHeader);
        // Block this token until it would have expired anyway
        long remaining = tokenUtil.getRemainingMillis(authorizationHeader);
        keyValueStore.save(TokenUtil.BLACKLIST_PREFIX + tokenUtil.stripBearer(authorizationHeader), "1",
                Duration.ofMillis(Math.max(remaining, 1000)));
        log.info("User {} logged out", userId);
        return new MessageResponseDto("Logged out successfully");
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
