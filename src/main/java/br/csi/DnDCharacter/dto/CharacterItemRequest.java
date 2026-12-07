package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "CharacterItemRequest", description = "Item a ser adicionado ao inventário do personagem")
public class CharacterItemRequest {

    @Schema(description = "ID do item criado pelo mesmo usuário do personagem", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long itemId;

    @Schema(description = "Quantidade do item no inventário", example = "1", minimum = "1", defaultValue = "1")
    private Integer quantity = 1;

    @Schema(description = "Indica se o item está equipado", example = "false", defaultValue = "false")
    private Boolean equipped = false;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Boolean getEquipped() { return equipped; }
    public void setEquipped(Boolean equipped) { this.equipped = equipped; }
}
