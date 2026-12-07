package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.model.CharacterItem;
import br.csi.DnDCharacter.model.CharacterSheet;
import br.csi.DnDCharacter.model.Item;
import br.csi.DnDCharacter.repository.CharacterItemRepository;
import br.csi.DnDCharacter.repository.CharacterSheetRepository;
import br.csi.DnDCharacter.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CharacterItemService {

    @Autowired
    private CharacterItemRepository characterItemRepository;

    @Autowired
    private CharacterSheetRepository characterSheetRepository;

    @Autowired
    private ItemRepository itemRepository;

    public List<CharacterItem> listarPorPersonagem(Long characterId) {
        return characterItemRepository.findByCharacterId(characterId);
    }

    public CharacterItem adicionar(Long characterId, Long itemId, Integer quantity, Boolean equipped) {
        CharacterSheet character = characterSheetRepository.findById(characterId)
                .orElseThrow(() -> new IllegalArgumentException("Personagem não encontrado."));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado."));
        if (!character.getUser().getId().equals(item.getUser().getId())) {
            throw new IllegalArgumentException("O personagem e o item devem pertencer ao mesmo usuário.");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        CharacterItem characterItem = characterItemRepository
                .findByCharacterIdAndItemId(characterId, itemId)
                .orElse(new CharacterItem());
        characterItem.setCharacter(character);
        characterItem.setItem(item);
        characterItem.setQuantity(quantity);
        characterItem.setEquipped(equipped != null && equipped);
        return characterItemRepository.save(characterItem);
    }

    public CharacterItem atualizar(Long characterId, Long itemId, Integer quantity, Boolean equipped) {
        CharacterItem characterItem = characterItemRepository
                .findByCharacterIdAndItemId(characterId, itemId)
                .orElseThrow(() -> new IllegalArgumentException("O item não está no inventário do personagem."));
        if (quantity != null) {
            if (quantity <= 0) {
                throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            }
            characterItem.setQuantity(quantity);
        }
        if (equipped != null) {
            characterItem.setEquipped(equipped);
        }
        return characterItemRepository.save(characterItem);
    }

    public void remover(Long characterId, Long itemId) {
        CharacterItem characterItem = characterItemRepository
                .findByCharacterIdAndItemId(characterId, itemId)
                .orElseThrow(() -> new IllegalArgumentException("O item não está no inventário do personagem."));
        characterItemRepository.delete(characterItem);
    }
}
