package com.quick_pay.user_service.controller;

import com.quick_pay.user_service.dto.JwtResponse;
import com.quick_pay.user_service.dto.LoginRequest;
import com.quick_pay.user_service.dto.SignUpRequest;
import com.quick_pay.user_service.entity.User;
import com.quick_pay.user_service.repository.UserRepository;
import com.quick_pay.user_service.util.JWTUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JWTUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JWTUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }


    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody SignUpRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            return ResponseEntity.badRequest().body("User Already Exists..!!");
        }
        User user = new User(request.getName(), request.getEmail(), passwordEncoder.encode(request.getPassword()), "ROLE_USER");
        //Save New User
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok("User Registered Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> registeredUser = userRepository.findByEmail(request.getEmail());
        if (registeredUser.isEmpty()) {
            return ResponseEntity.status(401).body("User Not Found..!!");
        }
        User user = registeredUser.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid Credentials..!!");
        }
        //Add Role to Claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());

        //Generate Token with claims
        String token = jwtUtil.generateToken(claims, user.getEmail());

        return ResponseEntity.ok(new JwtResponse(token));
    }
}
