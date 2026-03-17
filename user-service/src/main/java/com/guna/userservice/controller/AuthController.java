package com.guna.userservice.controller;

import com.guna.userservice.entity.User;
import com.guna.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ✅ Register — first user becomes ADMIN, rest become STUDENT
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return "Email already registered";
        }

        long userCount = userRepository.count();
        user.setRole(userCount == 0 ? "ADMIN" : "STUDENT");

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "User Registered Successfully";
    }

    // 🔐 Login
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User user) {
        Map<String, String> response = new HashMap<>();

        User dbUser = userRepository.findByEmail(user.getEmail()).orElse(null);

        if (dbUser == null) {
            response.put("message", "User Not Found");
            return response;
        }

        if (!passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            response.put("message", "Invalid Password");
            return response;
        }

        response.put("message", "Login Successful");
        response.put("name", dbUser.getName());
        response.put("email", dbUser.getEmail());
        response.put("role", dbUser.getRole());
        return response;
    }
}
