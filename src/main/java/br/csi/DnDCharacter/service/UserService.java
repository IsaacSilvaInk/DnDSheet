package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> listarTodos() {
        return userRepository.findAll();
    }

    public Optional<User> buscarPorId(Long id) {
        return userRepository.findById(id);
    }

    public User salvar(User user) {
        if (user.getId() == null && userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        if (user.getName() == null || user.getName().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("O e-mail é obrigatório.");
        }
        return userRepository.save(user);
    }

    public void excluir(Long id) {
        userRepository.deleteById(id);
    }

    public Optional<User> autenticar(String email, String password) {
        return userRepository.findByEmailAndPassword(email, password);
    }
}
