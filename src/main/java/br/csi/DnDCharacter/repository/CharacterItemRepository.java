package br.csi.DnDCharacter.repository;

import br.csi.DnDCharacter.model.CharacterItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterItemRepository extends JpaRepository<CharacterItem, Long> {
    List<CharacterItem> findByCharacterId(Long characterId);
    Optional<CharacterItem> findByCharacterIdAndItemId(Long characterId, Long itemId);
}
