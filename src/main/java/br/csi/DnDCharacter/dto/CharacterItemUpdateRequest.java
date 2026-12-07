package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "CharacterItemUpdateRequest", description = "Campos opcionais para atualizar um item no inventário")
public class CharacterItemUpdateRequest {

    @Schema(description = "Nova quantidade do item", example = "2", minimum = "1")
    private Integer quantity;

    @Schema(description = "Novo estado de equipamento", example = "true")
    private Boolean equipped;

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Boolean getEquipped() { return equipped; }
    public void setEquipped(Boolean equipped) { this.equipped = equipped; }
}
