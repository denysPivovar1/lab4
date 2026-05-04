package com.example.demo.controller;

import com.auth0.jwk.Jwk;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.UrlJwkProvider;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.json.JSONObject;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.net.URL;
import java.security.interfaces.RSAPublicKey;

@RestController
public class UserController {

    @GetMapping("/user-info")
    public ResponseEntity<?> userInfo(
            @CookieValue(value = "access_token", required = false) String token) {

        if (token == null) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        try {
            String jwksUrl = "https://localhost:10443/.well-known/jwks";

            JwkProvider provider = new UrlJwkProvider(new URL(jwksUrl));

            DecodedJWT decodedJWT = JWT.decode(token);
            Jwk jwk = provider.get(decodedJWT.getKeyId());

            Algorithm algorithm = Algorithm.RSA256(
                    (RSAPublicKey) jwk.getPublicKey(),
                    null
            );

            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer("https://localhost:10443")
                    .build();

            DecodedJWT jwt = verifier.verify(token);

            JSONObject filteredData = new JSONObject();
            filteredData.put("name", jwt.getClaim("name").asString());
            filteredData.put("email", jwt.getClaim("email").asString());
            filteredData.put("id", jwt.getClaim("sub").asString());
            filteredData.put("avatar", jwt.getClaim("avatar").asString());

            return ResponseEntity.ok(filteredData.toString(4));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body("Invalid token: " + e.getMessage());
        }
    }
}