package br.csi.DnDCharacter.security;

import br.csi.DnDCharacter.service.TokenServiceJWT;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutenticacaoFilterTest {

    private static final String SECRET = "a-test-secret-with-at-least-32-bytes";
    private TokenServiceJWT tokenService;
    private UserDetailsService userDetailsService;
    private AutenticacaoFilter filter;

    @BeforeEach
    void setUp() {
        tokenService = new TokenServiceJWT(SECRET, "dnd-test", 600);
        userDetailsService = mock(UserDetailsService.class);
        filter = new AutenticacaoFilter(tokenService, userDetailsService);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void autenticaRequisicaoComBearerValido() throws Exception {
        var user = User.withUsername("aria@example.com")
                .password("encoded")
                .authorities("ROLE_USER")
                .build();
        when(userDetailsService.loadUserByUsername("aria@example.com")).thenReturn(user);
        String token = tokenService.gerarToken(user);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals("aria@example.com", SecurityContextHolder.getContext().getAuthentication().getName());
        assertEquals(1, SecurityContextHolder.getContext().getAuthentication().getAuthorities().size());
        verify(chain).doFilter(request, response);
    }

    @Test
    void rejeitaTokenMalformadoEDeixaRequisicaoSemTokenProsseguir() throws Exception {
        MockHttpServletRequest invalidRequest = new MockHttpServletRequest();
        invalidRequest.addHeader("Authorization", "Bearer not.a.jwt");
        MockHttpServletResponse invalidResponse = new MockHttpServletResponse();
        FilterChain invalidChain = mock(FilterChain.class);

        filter.doFilter(invalidRequest, invalidResponse, invalidChain);

        assertEquals(401, invalidResponse.getStatus());
        verifyNoInteractions(invalidChain);

        MockHttpServletRequest anonymousRequest = new MockHttpServletRequest();
        MockHttpServletResponse anonymousResponse = new MockHttpServletResponse();
        FilterChain anonymousChain = mock(FilterChain.class);
        filter.doFilter(anonymousRequest, anonymousResponse, anonymousChain);
        verify(anonymousChain).doFilter(anonymousRequest, anonymousResponse);
    }
}
