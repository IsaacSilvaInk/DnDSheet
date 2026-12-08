package br.csi.DnDCharacter;

import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.UserRepository;
import br.csi.DnDCharacter.service.TokenServiceJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenServiceJWT tokenService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void cadastroLoginEAutorizacaoDeUsuarioComum() throws Exception {
        String password = "good-secret-123";
        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Aria Silva","email":"security-flow@example.com","password":"good-secret-123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist());

        User user = userRepository.findByEmail("security-flow@example.com").orElseThrow();
        assertTrue(passwordEncoder.matches(password, user.getPassword()));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"email":"security-flow@example.com","password":"good-secret-123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"email":"security-flow@example.com","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized());

        String token = tokenService.gerarToken(
                userDetailsService.loadUserByUsername(user.getEmail()));
        mockMvc.perform(get("/api/characters"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/characters/user/" + user.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/characters/user/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioAdminPodeConsultarUsuariosSemExporHashes() throws Exception {
        User admin = new User();
        admin.setName("Admin");
        admin.setEmail("security-admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin-secret-123"));
        admin.setRole("ROLE_ADMIN");
        admin = userRepository.save(admin);
        String token = tokenService.gerarToken(
                userDetailsService.loadUserByUsername(admin.getEmail()));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString(admin.getPassword()))))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }
}
