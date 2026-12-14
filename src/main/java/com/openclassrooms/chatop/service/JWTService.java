package com.openclassrooms.chatop.service;


import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;


@Service
public class JWTService {


    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    
    public JWTService(JwtEncoder jwtEncoder, JwtDecoder jwtDecoder) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
    }

    public boolean verifyBearerToken(String authorizationHeader) {
        if (authorizationHeader == null) {
            return false;
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            return false;
        }

        try {
            this.jwtDecoder.decode(token);
            return true;
        } catch (JwtException exception) {
            return false;
        }
    }

    private String _generateToken(String subject) {
        Instant now = Instant.now();
            JwtClaimsSet claims = JwtClaimsSet.builder()
                      .issuer("self")
                      .issuedAt(now)
                      .expiresAt(now.plus(1, ChronoUnit.DAYS))
                      .subject(subject)
                      .build();
        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims);
        return this.jwtEncoder.encode(jwtEncoderParameters).getTokenValue();
    }

    public String generateToken(Authentication authentication) {
               return this._generateToken(authentication.getName());
    }

    public String generateToken(String s) {
               return this._generateToken(s);
    }
}