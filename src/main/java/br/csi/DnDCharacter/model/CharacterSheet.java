package br.csi.DnDCharacter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "\"character\"")
@Schema(name = "CharacterSheet", description = "Ficha de personagem de D&D 5ª edição")
public class CharacterSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador da ficha", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    @Schema(description = "Usuário proprietário da ficha", accessMode = Schema.AccessMode.READ_ONLY)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "character_class_id")
    @Schema(description = "Classe customizada associada à ficha; definida por classId na criação e atualização")
    private CharacterClass characterClass;

    @Column(nullable = false, length = 100)
    @Schema(description = "Nome do personagem", example = "Aria Ventobravo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Column(nullable = false, length = 50)
    @Schema(description = "Raça ou espécie do personagem", example = "Elfa", requiredMode = Schema.RequiredMode.REQUIRED)
    private String race;

    @Column(nullable = false)
    @Schema(description = "Nível do personagem, de 1 a 20", example = "1", minimum = "1", maximum = "20")
    private Short level = 1;

    @Column(length = 50)
    @Schema(description = "Antecedente do personagem", example = "Acólita")
    private String background;

    @Column(length = 50)
    @Schema(description = "Tendência do personagem", example = "Neutra e Boa")
    private String alignment;

    @Column(name = "experience_points", nullable = false)
    @Schema(description = "Pontos de experiência acumulados", example = "0", minimum = "0")
    private Integer experiencePoints = 0;

    @Column(name = "proficiency_bonus", nullable = false)
    @Schema(description = "Bônus de proficiência", example = "2")
    private Short proficiencyBonus = 2;

    @Schema(description = "Valor base de Força, de 1 a 30; bônus da classe é informado separadamente", example = "14", minimum = "1", maximum = "30")
    private Short strength = 10;
    @Schema(description = "Valor base de Destreza, de 1 a 30; bônus da classe é informado separadamente", example = "12", minimum = "1", maximum = "30")
    private Short dexterity = 10;
    @Schema(description = "Valor base de Constituição, de 1 a 30; bônus da classe é informado separadamente", example = "13", minimum = "1", maximum = "30")
    private Short constitution = 10;
    @Schema(description = "Valor base de Inteligência, de 1 a 30; bônus da classe é informado separadamente", example = "10", minimum = "1", maximum = "30")
    private Short intelligence = 10;
    @Schema(description = "Valor base de Sabedoria, de 1 a 30; bônus da classe é informado separadamente", example = "15", minimum = "1", maximum = "30")
    private Short wisdom = 10;
    @Schema(description = "Valor base de Carisma, de 1 a 30; bônus da classe é informado separadamente", example = "11", minimum = "1", maximum = "30")
    private Short charisma = 10;

    @Column(name = "armor_class", nullable = false)
    @Schema(description = "Classe de Armadura", example = "15", minimum = "1")
    private Short armorClass = 10;

    @Column(nullable = false)
    @Schema(description = "Modificador de iniciativa", example = "2")
    private Short initiative = 0;

    @Column(nullable = false)
    @Schema(description = "Deslocamento em pés", example = "30", minimum = "0")
    private Short speed = 30;

    @Column(name = "max_hit_points", nullable = false)
    @Schema(description = "Pontos de vida máximos", example = "12", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer maxHitPoints;

    @Column(name = "current_hit_points", nullable = false)
    @Schema(description = "Pontos de vida atuais; se omitido na criação, recebe o valor máximo", example = "12", minimum = "0")
    private Integer currentHitPoints;

    @Column(name = "temporary_hit_points", nullable = false)
    @Schema(description = "Pontos de vida temporários", example = "0", minimum = "0")
    private Integer temporaryHitPoints = 0;

    @Column(name = "hit_dice", length = 20)
    @Schema(description = "Dados de vida", example = "1d10")
    private String hitDice;

    @Column(name = "personality_traits", columnDefinition = "TEXT")
    @Schema(description = "Traços de personalidade")
    private String personalityTraits;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Ideais do personagem")
    private String ideals;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Vínculos do personagem")
    private String bonds;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Fraquezas do personagem")
    private String flaws;

    @JsonIgnore
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    @Schema(description = "Itens associados; consulte a rota de inventário do personagem", accessMode = Schema.AccessMode.READ_ONLY)
    private List<CharacterItem> inventory = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public CharacterClass getCharacterClass() { return characterClass; }
    public void setCharacterClass(CharacterClass characterClass) { this.characterClass = characterClass; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRace() { return race; }
    public void setRace(String race) { this.race = race; }
    public Short getLevel() { return level; }
    public void setLevel(Short level) { this.level = level; }
    public String getBackground() { return background; }
    public void setBackground(String background) { this.background = background; }
    public String getAlignment() { return alignment; }
    public void setAlignment(String alignment) { this.alignment = alignment; }
    public Integer getExperiencePoints() { return experiencePoints; }
    public void setExperiencePoints(Integer experiencePoints) { this.experiencePoints = experiencePoints; }
    public Short getProficiencyBonus() { return proficiencyBonus; }
    public void setProficiencyBonus(Short proficiencyBonus) { this.proficiencyBonus = proficiencyBonus; }
    public Short getStrength() { return strength; }
    public void setStrength(Short strength) { this.strength = strength; }
    public Short getDexterity() { return dexterity; }
    public void setDexterity(Short dexterity) { this.dexterity = dexterity; }
    public Short getConstitution() { return constitution; }
    public void setConstitution(Short constitution) { this.constitution = constitution; }
    public Short getIntelligence() { return intelligence; }
    public void setIntelligence(Short intelligence) { this.intelligence = intelligence; }
    public Short getWisdom() { return wisdom; }
    public void setWisdom(Short wisdom) { this.wisdom = wisdom; }
    public Short getCharisma() { return charisma; }
    public void setCharisma(Short charisma) { this.charisma = charisma; }
    public Short getArmorClass() { return armorClass; }
    public void setArmorClass(Short armorClass) { this.armorClass = armorClass; }
    public Short getInitiative() { return initiative; }
    public void setInitiative(Short initiative) { this.initiative = initiative; }
    public Short getSpeed() { return speed; }
    public void setSpeed(Short speed) { this.speed = speed; }
    public Integer getMaxHitPoints() { return maxHitPoints; }
    public void setMaxHitPoints(Integer maxHitPoints) { this.maxHitPoints = maxHitPoints; }
    public Integer getCurrentHitPoints() { return currentHitPoints; }
    public void setCurrentHitPoints(Integer currentHitPoints) { this.currentHitPoints = currentHitPoints; }
    public Integer getTemporaryHitPoints() { return temporaryHitPoints; }
    public void setTemporaryHitPoints(Integer temporaryHitPoints) { this.temporaryHitPoints = temporaryHitPoints; }
    public String getHitDice() { return hitDice; }
    public void setHitDice(String hitDice) { this.hitDice = hitDice; }
    public String getPersonalityTraits() { return personalityTraits; }
    public void setPersonalityTraits(String personalityTraits) { this.personalityTraits = personalityTraits; }
    public String getIdeals() { return ideals; }
    public void setIdeals(String ideals) { this.ideals = ideals; }
    public String getBonds() { return bonds; }
    public void setBonds(String bonds) { this.bonds = bonds; }
    public String getFlaws() { return flaws; }
    public void setFlaws(String flaws) { this.flaws = flaws; }
    public List<CharacterItem> getInventory() { return inventory; }
    public void setInventory(List<CharacterItem> inventory) { this.inventory = inventory; }

    @Transient
    @Schema(description = "Força base somada ao bônus da classe", example = "16", accessMode = Schema.AccessMode.READ_ONLY)
    public Short getEffectiveStrength() { return addClassBonus(strength, "strength"); }
    @Transient
    @Schema(description = "Destreza base somada ao bônus da classe", example = "12", accessMode = Schema.AccessMode.READ_ONLY)
    public Short getEffectiveDexterity() { return addClassBonus(dexterity, "dexterity"); }
    @Transient
    @Schema(description = "Constituição base somada ao bônus da classe", example = "13", accessMode = Schema.AccessMode.READ_ONLY)
    public Short getEffectiveConstitution() { return addClassBonus(constitution, "constitution"); }
    @Transient
    @Schema(description = "Inteligência base somada ao bônus da classe", example = "10", accessMode = Schema.AccessMode.READ_ONLY)
    public Short getEffectiveIntelligence() { return addClassBonus(intelligence, "intelligence"); }
    @Transient
    @Schema(description = "Sabedoria base somada ao bônus da classe", example = "15", accessMode = Schema.AccessMode.READ_ONLY)
    public Short getEffectiveWisdom() { return addClassBonus(wisdom, "wisdom"); }
    @Transient
    @Schema(description = "Carisma base somado ao bônus da classe", example = "11", accessMode = Schema.AccessMode.READ_ONLY)
    public Short getEffectiveCharisma() { return addClassBonus(charisma, "charisma"); }

    private Short addClassBonus(Short baseValue, String attribute) {
        if (characterClass == null) {
            return baseValue;
        }
        int total = baseValue == null ? 0 : baseValue;
        for (CharacterClassAttributeBonus bonus : characterClass.getBonuses()) {
            if (attribute.equals(bonus.getAttribute())) {
                if (bonus.getBonus() != null) {
                    total += bonus.getBonus();
                }
            }
        }
        return (short) total;
    }
}
