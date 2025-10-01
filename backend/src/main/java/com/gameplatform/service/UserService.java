package com.gameplatform.service;

import com.gameplatform.dto.AuthRequest;
import com.gameplatform.dto.RegisterRequest;
import com.gameplatform.dto.OtpRequest;
import com.gameplatform.dto.VerifyOtpRequest;
import com.gameplatform.model.User;
import com.gameplatform.model.OtpVerification;
import com.gameplatform.repository.GameSessionRepository;
import com.gameplatform.repository.UserRepository;
import com.gameplatform.repository.OtpVerificationRepository;
import com.gameplatform.service.EmailService;
import com.gameplatform.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private OtpVerificationRepository otpRepository;

    @Autowired
    private EmailService emailService;

    public Map<String, Object> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User(request.getEmail(), passwordEncoder.encode(request.getPassword()), request.getName());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", getUserInfo(user));
        return response;
    }
    
    public Map<String, Object> sendOtp(OtpRequest request) {
        try {
            String otp = generateOtp();
            otpRepository.deleteByEmail(request.getEmail());
            otpRepository.save(new OtpVerification(request.getEmail(), otp, LocalDateTime.now().plusMinutes(5), "registration"));
            
            emailService.sendOtpEmail(request.getEmail(), request.getName(), otp);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "OTP sent to your email");
            response.put("otp", otp); // For testing only - remove in production
            return response;
        } catch (Exception e) {
            System.err.println("OTP generation failed: " + e.getMessage());
            throw new RuntimeException("Failed to send OTP");
        }
    }
    
    public Map<String, Object> verifyOtpAndRegister(VerifyOtpRequest request) {
        Optional<OtpVerification> otpOpt = otpRepository.findByEmailAndOtpAndVerifiedFalseAndExpiryTimeAfter(
            request.getEmail(), request.getOtp(), LocalDateTime.now());
        
        if (otpOpt.isEmpty()) {
            throw new RuntimeException("Invalid or expired OTP");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User(request.getEmail(), passwordEncoder.encode(request.getPassword()), request.getName());
        userRepository.save(user);
        
        otpRepository.delete(otpOpt.get());
        
        String token = jwtUtil.generateToken(user.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", getUserInfo(user));
        return response;
    }
    
    private String generateOtp() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }

    public Map<String, Object> login(AuthRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        User user = userOpt.get();
        String token = jwtUtil.generateToken(user.getEmail());
        

        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", getUserInfo(user));
        return response;
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User getUserById(String id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Map<String, Object> getUserProfile(String email) {
        User user = getUserByEmail(email);
        return getUserInfo(user);
    }

    public User saveUser(User user) {
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User updateBalance(String userId, double amount) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        user.setBalance(user.getBalance() + amount);
        return saveUser(user);
    }
    
    public Map<String, Object> googleAuth(Map<String, String> googleUser) {
        String email = googleUser.get("email");
        String name = googleUser.get("name");
        
        Optional<User> existingUser = userRepository.findByEmail(email);
        
        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
        } else {
            // Create new user with Google data
            user = new User(email, "", name); // No password for Google users
            user = userRepository.save(user);
        }
        
        String token = jwtUtil.generateToken(user.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", getUserInfo(user));
        return response;
    }
    


    public Map<String, Object> updateProfile(String email, String name, String newEmail, String currentPassword, String newPassword) {
        User user = getUserByEmail(email);
        
        // Update name and email
        user.setName(name);
        
        // Check if email is being changed and if it's already taken
        if (!user.getEmail().equals(newEmail)) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(newEmail);
        }
        
        // Update password if provided
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (currentPassword == null || currentPassword.trim().isEmpty()) {
                throw new RuntimeException("Current password is required to change password");
            }
            
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new RuntimeException("Current password is incorrect");
            }
            
            if (newPassword.length() < 6) {
                throw new RuntimeException("New password must be at least 6 characters");
            }
            
            user.setPassword(passwordEncoder.encode(newPassword));
        }
        
        User updatedUser = saveUser(user);
        return getUserInfo(updatedUser);
    }
    
    public Map<String, Object> addAdReward(String email, double reward) {
        User user = getUserByEmail(email);
        user.setBalance(user.getBalance() + reward);
        User updatedUser = saveUser(user);
        
        Map<String, Object> response = Map.of(
            "newBalance", updatedUser.getBalance(),
            "reward", reward
        );
        return response;
    }
    
    private double getMarginOfErrorByLevel(String level) {
        switch (level) {
            case "BEGINNER": return 0.50;
            case "EASY": return 0.40;
            case "MEDIUM": return 0.30;
            case "HARD": return 0.20;
            case "PROFESSIONAL": return 0.15;
            case "ELITE": return 0.10;
            default: return 0.50;
        }
    }

    private Map<String, Object> getUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("name", user.getName());
        userInfo.put("email", user.getEmail());
        userInfo.put("balance", user.getBalance());
        userInfo.put("freeAttempts", user.getFreeAttemptsLeft());
        userInfo.put("totalGames", user.getTotalGamesPlayed());
        userInfo.put("level", user.getLevel());
        userInfo.put("marginOfError", getMarginOfErrorByLevel(user.getLevel()));
        return userInfo;
    }
}