package br.csi.DnDCharacter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

@Entity
@Table(name = "character_items")
@Schema(name = "CharacterItem", description = "Associação de um item ao inventário de um personagem")
public class CharacterItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador da associação", example = "7", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Schema(description = "Personagem que possui o item", accessMode = Schema.AccessMode.READ_ONLY)
    private CharacterSheet character;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id", nullable = false)
    @Schema(description = "Dados do item associado")
    private Item item;

    @Column(nullable = false)
    @Schema(description = "Quantidade do item no inventário", example = "1", minimum = "1")
    private Integer quantity = 1;

    @Column(nullable = false)
    @Schema(description = "Indica se o item está equipado", example = "false")
    private Boolean equipped = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CharacterSheet getCharacter() { return character; }
    public void setCharacter(CharacterSheet character) { this.character = character; }
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Boolean getEquipped() { return equipped; }
    public void setEquipped(Boolean equipped) { this.equipped = equipped; }
}
