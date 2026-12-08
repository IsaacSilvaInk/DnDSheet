package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.dto.CharacterItemRequest;
import br.csi.DnDCharacter.dto.CharacterItemUpdateRequest;
import br.csi.DnDCharacter.model.CharacterItem;
import br.csi.DnDCharacter.service.CharacterItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/characters")
@Tag(name = "Inventário", description = "Itens associados às fichas")
@SecurityRequirement(name = "bearerAuth")
public class CharacterItemController {

    @Autowired
    private CharacterItemService characterItemService;

    @GetMapping("/{characterId}/items")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCharacterOwner(#characterId)")
    @Operation(summary = "Listar inventário", description = "Retorna os itens e suas quantidades/equipamento para a ficha informada.")
    @ApiResponse(responseCode = "200", description = "Inventário retornado; lista vazia quando não há itens",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CharacterItem.class))))
    public ResponseEntity<List<CharacterItem>> listar(
            @Parameter(description = "Identificador do personagem", example = "1") @PathVariable Long characterId) {
        return ResponseEntity.ok(characterItemService.listarPorPersonagem(characterId));
    }

    @PostMapping("/{characterId}/items")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCharacterOwner(#characterId)")
    @Operation(summary = "Adicionar item ao inventário", description = "Associa um item criado pelo mesmo usuário do personagem. Se o item já estiver no inventário, a quantidade informada substitui a atual.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Item adicionado ao inventário",
                    content = @Content(schema = @Schema(implementation = CharacterItem.class))),
            @ApiResponse(responseCode = "400", description = "Personagem/item inválido, proprietário diferente ou quantidade menor que 1",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"A quantidade deve ser maior que zero.\"}")))
    })
    public ResponseEntity<?> adicionar(
            @Parameter(description = "Identificador do personagem", example = "1") @PathVariable Long characterId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Identificador do item e dados da associação ao inventário", required = true,
                    content = @Content(schema = @Schema(implementation = CharacterItemRequest.class)))
            @RequestBody CharacterItemRequest payload) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(characterItemService.adicionar(characterId, payload.getItemId(), payload.getQuantity(), payload.getEquipped()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage() == null ? "Dados do item inválidos." : e.getMessage()));
        }
    }

    @PutMapping("/{characterId}/items/{itemId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCharacterOwner(#characterId)")
    @Operation(summary = "Atualizar item do inventário", description = "Atualiza a quantidade e/ou o estado equipado. Campos omitidos permanecem inalterados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Associação atualizada",
                    content = @Content(schema = @Schema(implementation = CharacterItem.class))),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida ou item não associado à ficha",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"O item não está no inventário do personagem.\"}")))
    })
    public ResponseEntity<?> atualizar(
                                       @Parameter(description = "Identificador do personagem", example = "1") @PathVariable Long characterId,
                                       @Parameter(description = "Identificador do item", example = "12") @PathVariable Long itemId,
                                       @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                               description = "Quantidade e/ou estado de equipamento a atualizar", required = true,
                                               content = @Content(schema = @Schema(implementation = CharacterItemUpdateRequest.class)))
                                       @RequestBody CharacterItemUpdateRequest payload) {
        try {
            return ResponseEntity.ok(characterItemService.atualizar(characterId, itemId, payload.getQuantity(), payload.getEquipped()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{characterId}/items/{itemId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCharacterOwner(#characterId)")
    @Operation(summary = "Remover item do inventário", description = "Desassocia o item do personagem sem excluir o item do catálogo do usuário.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Item removido do inventário"),
            @ApiResponse(responseCode = "404", description = "Item não associado ao personagem",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"O item não está no inventário do personagem.\"}")))
    })
    public ResponseEntity<?> remover(
            @Parameter(description = "Identificador do personagem", example = "1") @PathVariable Long characterId,
            @Parameter(description = "Identificador do item", example = "12") @PathVariable Long itemId) {
        try {
            characterItemService.remover(characterId, itemId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }
}
