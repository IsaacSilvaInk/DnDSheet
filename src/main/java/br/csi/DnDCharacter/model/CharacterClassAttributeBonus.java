package br.csi.DnDCharacter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

@Entity
@Table(name = "character_class_attribute_bonuses")
@Schema(name = "CharacterClassAttributeBonus", description = "Bônus de uma classe aplicado a um atributo")
public class CharacterClassAttributeBonus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador do bônus", example = "4", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_class_id", nullable = false)
    @Schema(description = "Classe à qual o bônus pertence", accessMode = Schema.AccessMode.READ_ONLY)
    private CharacterClass characterClass;

    @Column(nullable = false, length = 20)
    @Schema(description = "Atributo afetado: strength, dexterity, constitution, intelligence, wisdom ou charisma",
            example = "strength", allowableValues = {"strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String attribute;

    @Column(nullable = false)
    @Schema(description = "Valor somado ao atributo base", example = "2", defaultValue = "0")
    private Short bonus = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CharacterClass getCharacterClass() { return characterClass; }
    public void setCharacterClass(CharacterClass characterClass) { this.characterClass = characterClass; }
    public String getAttribute() { return attribute; }
    public void setAttribute(String attribute) { this.attribute = attribute; }
    public Short getBonus() { return bonus; }
    public void setBonus(Short bonus) { this.bonus = bonus; }
}
