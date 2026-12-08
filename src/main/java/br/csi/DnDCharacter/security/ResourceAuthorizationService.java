package br.csi.DnDCharacter.security;

import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.CharacterClassRepository;
import br.csi.DnDCharacter.repository.CharacterSheetRepository;
import br.csi.DnDCharacter.repository.ItemRepository;
import br.csi.DnDCharacter.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ResourceAuthorizationService {

    private final UserRepository userRepository;
    private final CharacterSheetRepository characterSheetRepository;
    private final CharacterClassRepository characterClassRepository;
    private final ItemRepository itemRepository;

    public ResourceAuthorizationService(
            UserRepository userRepository,
            CharacterSheetRepository characterSheetRepository,
            CharacterClassRepository characterClassRepository,
            ItemRepository itemRepository) {
        this.userRepository = userRepository;
        this.characterSheetRepository = characterSheetRepository;
        this.characterClassRepository = characterClassRepository;
        this.itemRepository = itemRepository;
    }

    public boolean isCurrentUser(Long userId) {
        return currentUserId().filter(userId::equals).isPresent();
    }

    public boolean isCharacterOwner(Long characterId) {
        return characterSheetRepository.findById(characterId)
                .map(character -> character.getUser() != null
                        && currentUserId().filter(character.getUser().getId()::equals).isPresent())
                .orElse(false);
    }

    public boolean isClassOwner(Long classId) {
        return characterClassRepository.findById(classId)
                .map(characterClass -> currentUserId()
                        .filter(characterClass.getUser().getId()::equals).isPresent())
                .orElse(false);
    }

    public boolean isItemOwner(Long itemId) {
        return itemRepository.findById(itemId)
                .map(item -> currentUserId().filter(item.getUser().getId()::equals).isPresent())
                .orElse(false);
    }

    private Optional<Long> currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(authentication.getName()).map(User::getId);
    }
}
