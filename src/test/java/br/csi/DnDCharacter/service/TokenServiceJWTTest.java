package br.csi.DnDCharacter.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceJWTTest {

    private static final String SECRET = "a-test-secret-with-at-least-32-bytes";
    private TokenServiceJWT tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenServiceJWT(SECRET, "dnd-test", 600);
    }

    @Test
    void geraEValidaTokenComSubjectEAutoridade() {
        var user = User.withUsername("aria@example.com")
                .password("encoded")
                .authorities("ROLE_USER")
                .build();

        String token = tokenService.gerarToken(user);

        assertEquals("aria@example.com", tokenService.getSubject(token));
        assertEquals("ROLE_USER", JWT.decode(token).getClaim("authorities").asList(String.class).get(0));
    }

    @Test
    void rejeitaTokenExpiradoAssinaturaInvalidaEFormatoMalformado() {
        String expired = JWT.create()
                .withIssuer("dnd-test")
                .withSubject("aria@example.com")
                .withExpiresAt(Date.from(Instant.now().minusSeconds(1)))
                .sign(Algorithm.HMAC256(SECRET));
        String invalidSignature = JWT.create()
                .withIssuer("dnd-test")
                .withSubject("aria@example.com")
                .withExpiresAt(Date.from(Instant.now().plusSeconds(60)))
                .sign(Algorithm.HMAC256("another-test-secret-with-at-least-32-bytes"));

        assertThrows(JWTVerificationException.class, () -> tokenService.getSubject(expired));
        assertThrows(JWTVerificationException.class, () -> tokenService.getSubject(invalidSignature));
        assertThrows(JWTVerificationException.class, () -> tokenService.getSubject("not.a.jwt"));
    }

    @Test
    void falhaComMensagemClaraQuandoSegredoNaoFoiConfigurado() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new TokenServiceJWT("", "dnd-test", 600));

        assertTrue(error.getMessage().contains("processo atual"));
    }
}
