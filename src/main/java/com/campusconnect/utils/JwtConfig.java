package com.campusconnect.utils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
public class JwtConfig {
    @Value("${jwt.secret:tempSecretKey}")
    private String jwtSecret;
    
    @Value ("${jwt.accessTokenExpirationMs:3600000}")
    private long accessTokenExpirationMs;
    @Value ("${jwt.refreshTokenExpirationMs:604800000}")
    private long refreshTokenExpirationMs;
    
    @Bean
    public SecretKey secretKey() {
        byte[] decodedKey = Base64.getDecoder().decode(jwtSecret);

        return new SecretKeySpec(decodedKey, "HmacSHA256");
    }
    
    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {
        return new NimbusJwtEncoder(
            new ImmutableSecret<>(secretKey)
        );
    }
    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {
        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
