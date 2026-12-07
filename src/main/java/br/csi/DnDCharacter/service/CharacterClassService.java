package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.model.CharacterClass;
import br.csi.DnDCharacter.model.CharacterClassAttributeBonus;
import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.CharacterClassRepository;
import br.csi.DnDCharacter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CharacterClassService {

    @Autowired
    private CharacterClassRepository characterClassRepository;

    @Autowired
    private UserRepository userRepository;

    public List<CharacterClass> listarTodos() {
        return characterClassRepository.findAll();
    }

    public List<CharacterClass> listarPorUsuario(Long userId) {
        return characterClassRepository.findByUserId(userId);
    }

    public Optional<CharacterClass> buscarPorId(Long id) {
        return characterClassRepository.findById(id);
    }

    public CharacterClass salvar(Long userId, CharacterClass characterClass) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        if (characterClass.getId() != null) {
            CharacterClass existing = characterClassRepository.findById(characterClass.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Classe não encontrada."));
            if (existing.getUser() == null || !existing.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("A classe não pertence a este usuário.");
            }
        }
        if (characterClass.getName() == null || characterClass.getName().isBlank()) {
            throw new IllegalArgumentException("O nome da classe é obrigatório.");
        }

        characterClass.setUser(user);
        if (characterClass.getBonuses() != null) {
            characterClass.getBonuses().removeIf(bonus -> {
                if (bonus.getAttribute() == null) {
                    return true;
                }
                return !List.of("strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma")
                        .contains(bonus.getAttribute());
            });
            for (CharacterClassAttributeBonus bonus : characterClass.getBonuses()) {
                if (bonus.getBonus() == null) {
                    bonus.setBonus((short) 0);
                }
                bonus.setCharacterClass(characterClass);
            }
        }
        return characterClassRepository.save(characterClass);
    }

    public void excluir(Long id) {
        characterClassRepository.deleteById(id);
    }
}
