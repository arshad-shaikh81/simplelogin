package org.example.simplelogin.service;

import org.example.simplelogin.dto.LoginRequest;
import org.example.simplelogin.dto.SignupRequest;
import org.example.simplelogin.entity.User;
import org.example.simplelogin.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.emailService = emailService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(SignupRequest request) {

        // 1. Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // 2. Map DTO -> Entity
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // never save plain text
        user.setTermsAccepted(request.isTermsAccepted());

        // 3. Save to DB
        return userRepository.save(user);
    }

    public User loginUser(LoginRequest request) {

        // 1. Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        // 2. Accept the real password, or an unexpired temporary one
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            user.setTempPassword(null, null);
        } else if (user.getTempPasswordHash() != null
                && LocalDateTime.now().isBefore(user.getTempPasswordExpiry())
                && passwordEncoder.matches(request.getPassword(), user.getTempPasswordHash())) {
            user.setPassword(user.getTempPasswordHash()); // temp password becomes the password
            user.setTempPassword(null, null);
        } else {
            throw new IllegalArgumentException("Invalid email or password"); // same message on purpose
        }

        // 3. Record this login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // 4. Credentials valid — return the user
        return user;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    // Emails a temporary password. The old password keeps working until the temporary one is used.
    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            // One email every 2 minutes (a 15 minute expiry with more than 13 left is too recent)
            if (user.getTempPasswordExpiry() != null
                    && user.getTempPasswordExpiry().isAfter(LocalDateTime.now().plusMinutes(13))) {
                return;
            }
            String tempPassword = generateTempPassword();
            try {
                emailService.sendTempPassword(user.getEmail(), tempPassword);
            } catch (RestClientException e) {
                log.error("Could not send temporary password email", e);
                return;
            }
            user.setTempPassword(passwordEncoder.encode(tempPassword),
                    LocalDateTime.now().plusMinutes(15));
            userRepository.save(user);
        });
    }

    private String generateTempPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public void changePassword(Long id, String currentPassword, String newPassword) {
        User user = getUserById(id);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setTempPassword(null, null);
        userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found");
        }
        userRepository.deleteById(id);
    }
}