package br.csi.DnDCharacter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "character_classes")
@Schema(name = "CharacterClass", description = "Classe customizada criada por um usuário")
public class CharacterClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador da classe", example = "3", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @Schema(description = "Usuário proprietário da classe", accessMode = Schema.AccessMode.READ_ONLY)
    private User user;

    @Column(nullable = false, length = 100)
    @Schema(description = "Nome da classe", example = "Guardião Arcano", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Descrição e características da classe")
    private String description;

    @Column(name = "hit_die", length = 10)
    @Schema(description = "Dado de vida da classe", example = "d10")
    private String hitDie;

    @OneToMany(mappedBy = "characterClass", cascade = CascadeType.ALL, orphanRemoval = true)
    @Schema(description = "Bônus aplicados aos atributos base dos personagens que usam esta classe")
    private List<CharacterClassAttributeBonus> bonuses = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getHitDie() { return hitDie; }
    public void setHitDie(String hitDie) { this.hitDie = hitDie; }
    public List<CharacterClassAttributeBonus> getBonuses() { return bonuses; }
    public void setBonuses(List<CharacterClassAttributeBonus> bonuses) { this.bonuses = bonuses; }
}
