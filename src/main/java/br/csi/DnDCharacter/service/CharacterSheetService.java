package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.model.CharacterClass;
import br.csi.DnDCharacter.model.CharacterSheet;
import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.CharacterClassRepository;
import br.csi.DnDCharacter.repository.CharacterSheetRepository;
import br.csi.DnDCharacter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CharacterSheetService {

    @Autowired
    private CharacterSheetRepository characterSheetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CharacterClassRepository characterClassRepository;

    public List<CharacterSheet> listarTodos() {
        return characterSheetRepository.findAll();
    }

    public List<CharacterSheet> listarPorUsuario(Long userId) {
        return characterSheetRepository.findByUserId(userId);
    }

    public Optional<CharacterSheet> buscarPorId(Long id) {
        return characterSheetRepository.findById(id);
    }

    public CharacterSheet salvar(Long userId, Long classId, CharacterSheet character) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        if (character.getId() != null) {
            CharacterSheet existing = characterSheetRepository.findById(character.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Personagem não encontrado."));
            if (existing.getUser() == null || !existing.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("O personagem não pertence a este usuário.");
            }
        }

        if (character.getName() == null || character.getName().isBlank()) {
            throw new IllegalArgumentException("O nome do personagem é obrigatório.");
        }
        if (character.getRace() == null || character.getRace().isBlank()) {
            throw new IllegalArgumentException("A raça do personagem é obrigatória.");
        }
        if (character.getMaxHitPoints() == null || character.getMaxHitPoints() <= 0) {
            throw new IllegalArgumentException("Os pontos de vida máximos devem ser maiores que zero.");
        }
        if (character.getCurrentHitPoints() == null) {
            character.setCurrentHitPoints(character.getMaxHitPoints());
        }
        if (character.getLevel() == null) {
            character.setLevel((short) 1);
        }

        validateAbility(character.getStrength(), "Força");
        validateAbility(character.getDexterity(), "Destreza");
        validateAbility(character.getConstitution(), "Constituição");
        validateAbility(character.getIntelligence(), "Inteligência");
        validateAbility(character.getWisdom(), "Sabedoria");
        validateAbility(character.getCharisma(), "Carisma");

        CharacterClass characterClass = null;
        if (classId != null) {
            characterClass = characterClassRepository.findById(classId)
                    .orElseThrow(() -> new IllegalArgumentException("Classe não encontrada."));
            if (!characterClass.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("A classe não pertence a este usuário.");
            }
        }

        character.setUser(user);
        character.setCharacterClass(characterClass);
        return characterSheetRepository.save(character);
    }

    public void excluir(Long id) {
        characterSheetRepository.deleteById(id);
    }

    private void validateAbility(Short value, String name) {
        if (value == null || value < 1 || value > 30) {
            throw new IllegalArgumentException(name + " deve estar entre 1 e 30.");
        }
    }
}
