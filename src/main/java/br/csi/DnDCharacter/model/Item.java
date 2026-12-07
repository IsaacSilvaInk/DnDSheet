package br.csi.DnDCharacter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "items")
@Schema(name = "Item", description = "Item customizado criado por um usuário")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador do item", example = "12", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @Schema(description = "Usuário proprietário do item", accessMode = Schema.AccessMode.READ_ONLY)
    private User user;

    @Column(nullable = false, length = 100)
    @Schema(description = "Nome do item", example = "Espada longa", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Descrição e propriedades do item")
    private String description;

    @Column(name = "item_type", length = 50)
    @Schema(description = "Categoria do item", example = "Arma")
    private String itemType;

    @Column(length = 50)
    @Schema(description = "Raridade do item", example = "Comum")
    private String rarity;

    @Column(nullable = false, precision = 8, scale = 2)
    @Schema(description = "Peso do item", example = "3.00", minimum = "0")
    private BigDecimal weight = BigDecimal.ZERO;

    @Column(length = 50)
    @Schema(description = "Custo do item, por exemplo em moedas", example = "15 po")
    private String cost;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }
    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public String getCost() { return cost; }
    public void setCost(String cost) { this.cost = cost; }
}
