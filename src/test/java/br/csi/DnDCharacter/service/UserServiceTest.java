package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.dto.DadosUsuario;
import br.csi.DnDCharacter.dto.UserRegistrationRequest;
import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void cadastraComSenhaCriptografadaERespostaSemDadosSensíveis() {
        when(userRepository.existsByEmail("aria@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        DadosUsuario result = userService.cadastrar(
                new UserRegistrationRequest("Aria Silva", "Aria@Example.com", "senha-segura-123"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        String encodedPassword = userCaptor.getValue().getPassword();
        assertNotEquals("senha-segura-123", encodedPassword);
        assertTrue(passwordEncoder.matches("senha-segura-123", encodedPassword));
        assertEquals("ROLE_USER", result.role());
        assertEquals("aria@example.com", result.email());
        assertFalse(result.toString().contains(encodedPassword));
        assertFalse(result.toString().contains("senha-segura-123"));
        assertNull(userService.buscarPorId(999L).orElse(null));
    }

    @Test
    void rejeitaEmailDuplicado() {
        when(userRepository.existsByEmail("aria@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.cadastrar(new UserRegistrationRequest("Aria", "aria@example.com", "senha-segura-123")));
        verify(userRepository, never()).save(any());
    }
}
