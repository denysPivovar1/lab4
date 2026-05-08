package com.example.demo.jwt;

import com.example.demo.openidconnect.OpenIdConnectProperties;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;
import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

@Component
public class JwtDecoder {
    private final OpenIdConnectProperties props;

    public JwtDecoder(OpenIdConnectProperties props) {
        this.props = props;
    }

    public Claims decodeToken(String token) {
        try {
            JWKSet jwkSet = JWKSet.load(new URL(props.getEndpoint() + "/.well-known/jwks"));
            List<JWK> keys = jwkSet.getKeys();

            if (keys.isEmpty()) {
                throw new RuntimeException("No keys found in JWK Set");
            }

            JWK jwk = keys.get(0);
            RSAPublicKey publicKey = (RSAPublicKey) jwk.toRSAKey().toPublicKey();

            return Jwts.parserBuilder().setSigningKey(publicKey).build().parseClaimsJws(token).getBody();
        } catch (Exception e) {
            throw new RuntimeException("Failed to decode a token");
        }
    }
}
