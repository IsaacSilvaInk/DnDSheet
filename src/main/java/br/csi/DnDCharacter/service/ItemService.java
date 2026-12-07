package br.csi.DnDCharacter.service;

import br.csi.DnDCharacter.model.Item;
import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.repository.ItemRepository;
import br.csi.DnDCharacter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Item> listarTodos() {
        return itemRepository.findAll();
    }

    public List<Item> listarPorUsuario(Long userId) {
        return itemRepository.findByUserId(userId);
    }

    public Optional<Item> buscarPorId(Long id) {
        return itemRepository.findById(id);
    }

    public Item salvar(Long userId, Item item) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        if (item.getId() != null) {
            Item existing = itemRepository.findById(item.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Item não encontrado."));
            if (existing.getUser() == null || !existing.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("O item não pertence a este usuário.");
            }
        }
        if (item.getName() == null || item.getName().isBlank()) {
            throw new IllegalArgumentException("O nome do item é obrigatório.");
        }
        if (item.getWeight() == null || item.getWeight().signum() < 0) {
            throw new IllegalArgumentException("O peso não pode ser negativo.");
        }
        item.setUser(user);
        return itemRepository.save(item);
    }

    public void excluir(Long id) {
        itemRepository.deleteById(id);
    }
}
