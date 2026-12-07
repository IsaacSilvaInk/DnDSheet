package br.csi.DnDCharacter.repository;

import br.csi.DnDCharacter.model.CharacterClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharacterClassRepository extends JpaRepository<CharacterClass, Long> {
    List<CharacterClass> findByUserId(Long userId);
}
