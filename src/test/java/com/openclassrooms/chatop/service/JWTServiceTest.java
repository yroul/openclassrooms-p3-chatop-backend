package com.openclassrooms.chatop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

class JWTServiceTest {

    private JWTService jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        String jwtKey = "this-is-a-test-secret-key-at-least-32-bytes";
        SecretKeySpec secretKey = new SecretKeySpec(jwtKey.getBytes(), "RSA");
        JwtEncoder jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey.getBytes()));
        jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();
        jwtService = new JWTService(jwtEncoder);
    }

    @Test
    void generateToken_shouldReturnDecodableTokenWithExpectedSubject() {
        String token = jwtService.generateToken("42");

        assertNotNull(token);
        Jwt decoded = jwtDecoder.decode(token);
        assertEquals("42", decoded.getSubject());
        assertEquals("self", decoded.getClaimAsString("iss"));
    }


}
