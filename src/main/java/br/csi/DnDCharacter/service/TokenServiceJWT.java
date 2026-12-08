package br.csi.DnDCharacter.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class TokenServiceJWT {

    private final Algorithm algorithm;
    private final String issuer;
    private final long expirationSeconds;

    public TokenServiceJWT(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.issuer}") String issuer,
            @Value("${security.jwt.expiration-seconds}") long expirationSeconds) {
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET não está disponível para o processo atual ou tem menos de 32 bytes. "
                            + "Configure a variável na execução da IDE ou inicie a aplicação após carregá-la.");
        }
        if (issuer == null || issuer.isBlank()) {
            throw new IllegalArgumentException("O emissor JWT deve ser configurado.");
        }
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("A expiração JWT deve ser positiva.");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.issuer = issuer;
        this.expirationSeconds = expirationSeconds;
    }

    public String gerarToken(UserDetails user) {
        Instant issuedAt = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(user.getUsername())
                .withIssuedAt(Date.from(issuedAt))
                .withExpiresAt(Date.from(issuedAt.plusSeconds(expirationSeconds)))
                .withClaim("authorities", user.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList())
                .sign(algorithm);
    }

    public String getSubject(String token) throws JWTVerificationException {
        return JWT.require(algorithm)
                .withIssuer(issuer)
                .build()
                .verify(token)
                .getSubject();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
