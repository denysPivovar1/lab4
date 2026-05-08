package com.example.demo.controller;

import com.example.demo.jwt.JwtDecoder;
import io.jsonwebtoken.Claims;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {
    private final JwtDecoder jwtDecoder;

    public UserController(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @GetMapping("/user-info")
    public ResponseEntity<?> userInfo(
            @CookieValue(value = "access_token", required = false) String token) {

        if (token == null) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        try {
            System.out.println("Got token: " + token);
            Claims claims = jwtDecoder.decodeToken(token);

            String userId = claims.getSubject();
            String username = claims.get( "name", String.class);
            String email = claims.get("email", String.class);

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("userId", userId);
            userInfo.put("username", username);
            userInfo.put("email", email);

            return ResponseEntity.ok(userInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body("Invalid token: " + e.getMessage());
        }
    }
}