package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.dto.DadosUsuario;
import br.csi.DnDCharacter.dto.UserRegistrationRequest;
import br.csi.DnDCharacter.dto.UserUpdateRequest;
import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<DadosUsuario> listarTodos() {
        return userRepository.findAll().stream().map(UserService::toResponse).toList();
    }

    public Optional<DadosUsuario> buscarPorId(Long id) {
        return userRepository.findById(id).map(UserService::toResponse);
    }

    public DadosUsuario cadastrar(UserRegistrationRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        validarSenha(request.password());

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");
        return toResponse(userRepository.save(user));
    }

    public Optional<DadosUsuario> atualizar(Long id, UserUpdateRequest request) {
        return userRepository.findById(id).map(user -> {
            String email = normalizeEmail(request.email());
            if (userRepository.existsByEmailAndIdNot(email, id)) {
                throw new IllegalArgumentException("E-mail já cadastrado.");
            }
            user.setName(request.name().trim());
            user.setEmail(email);
            if (request.password() != null && !request.password().isBlank()) {
                validarSenha(request.password());
                user.setPassword(passwordEncoder.encode(request.password()));
            }
            return toResponse(userRepository.save(user));
        });
    }

    public void excluir(Long id) {
        userRepository.deleteById(id);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static void validarSenha(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("A senha deve ter no máximo 72 bytes UTF-8.");
        }
    }

    private static DadosUsuario toResponse(User user) {
        return new DadosUsuario(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getActive(), user.getCreatedAt());
    }
}
