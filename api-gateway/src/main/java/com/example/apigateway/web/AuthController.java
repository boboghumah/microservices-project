package com.example.apigateway.web;

import com.example.apigateway.config.DemoAuthProperties;
import com.example.apigateway.config.JwtProperties;
import com.example.apigateway.dto.TokenRequest;
import com.example.apigateway.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestController
public class AuthController {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;
    private final DemoAuthProperties demoAuthProperties;

    public AuthController(JwtEncoder jwtEncoder,
                          JwtProperties jwtProperties,
                          DemoAuthProperties demoAuthProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
        this.demoAuthProperties = demoAuthProperties;
    }

    @PostMapping("/auth/token")
    public TokenResponse token(@Valid @RequestBody TokenRequest request) {
        if (!demoAuthProperties.username().equals(request.username())
                || !demoAuthProperties.password().equals(request.password())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid demo credentials");
        }

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(jwtProperties.ttlSeconds());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(request.username())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("scope", "orders.read orders.write")
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();

        return new TokenResponse(token, expiresAt);
    }
}
