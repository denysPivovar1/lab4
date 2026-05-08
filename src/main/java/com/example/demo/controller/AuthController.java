package com.example.demo.controller;

import com.example.demo.openidconnect.OpenIdConnectProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.io.IOException;
import java.util.Map;

@RestController
public class AuthController {
    private final OpenIdConnectProperties props;

    public AuthController(OpenIdConnectProperties props) {
        this.props = props;
    }

    @GetMapping("/login")
    public ResponseEntity<String> login(
            @CookieValue(value = "access_token", required = false) String token) {

        if (token != null) {
            return ResponseEntity.status(401).body("Already logged in");
        }

        String url = props.getEndpoint()
                + "/login/oauth/authorize"
                + "?response_type=code"
                + "&client_id=" + props.getClientId()
                + "&redirect_uri=" + props.getRedirectUri()
                + "&scope=openid profile email";

        return ResponseEntity.ok(url);
    }

    @GetMapping("/callback")
    public void callback(@RequestParam String code,
                         HttpServletResponse response) throws IOException {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("client_id", props.getClientId());
        form.add("client_secret", props.getClientSecret());
        form.add("redirect_uri", props.getRedirectUri());

        HttpEntity<MultiValueMap<String, String>> req = new HttpEntity<>(form, headers);

        ResponseEntity<Map> res = restTemplate.postForEntity(
                props.getEndpoint() + "/api/login/oauth/access_token",
                req,
                Map.class
        );

        String token = (String) res.getBody().get("access_token");

        Cookie cookie = new Cookie("access_token", token);
        cookie.setPath("/");

        response.addCookie(cookie);
        response.sendRedirect("/");
    }
}