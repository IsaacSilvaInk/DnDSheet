package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.model.Item;
import br.csi.DnDCharacter.service.ItemService;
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
@RequestMapping("/api/items")
@Tag(name = "Itens", description = "Itens customizados do usuário")
@SecurityRequirement(name = "bearerAuth")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Listar itens", description = "Retorna todos os itens customizados cadastrados.")
    @ApiResponse(responseCode = "200", description = "Lista de itens retornada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Item.class))))
    public ResponseEntity<List<Item>> listar() {
        return ResponseEntity.ok(itemService.listarTodos());
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCurrentUser(#userId)")
    @Operation(summary = "Listar itens de um usuário", description = "Retorna os itens criados pelo usuário informado.")
    @ApiResponse(responseCode = "200", description = "Lista de itens retornada; lista vazia quando o usuário não possui itens",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Item.class))))
    public ResponseEntity<List<Item>> listarPorUsuario(
            @Parameter(description = "Identificador do usuário proprietário", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(itemService.listarPorUsuario(userId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isItemOwner(#id)")
    @Operation(summary = "Buscar item por ID", description = "Retorna os dados de um item customizado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item encontrado",
                    content = @Content(schema = @Schema(implementation = Item.class))),
            @ApiResponse(responseCode = "404", description = "Item não encontrado",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"Item não encontrado.\"}")))
    })
    public ResponseEntity<?> buscarPorId(@Parameter(description = "Identificador do item", example = "12") @PathVariable Long id) {
        return itemService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Item não encontrado.")));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCurrentUser(#userId)")
    @Operation(summary = "Criar item", description = "Cadastra um item customizado pertencente ao usuário informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Item criado",
                    content = @Content(schema = @Schema(implementation = Item.class))),
            @ApiResponse(responseCode = "400", description = "Usuário inexistente, nome vazio ou peso negativo",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"O nome do item é obrigatório.\"}")))
    })
    public ResponseEntity<?> criar(
            @Parameter(description = "Identificador do usuário proprietário", example = "1", required = true) @RequestParam Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados do item", required = true,
                    content = @Content(schema = @Schema(implementation = Item.class)))
            @RequestBody Item item) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(itemService.salvar(userId, item));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or (@resourceAuthorizationService.isCurrentUser(#userId) and @resourceAuthorizationService.isItemOwner(#id))")
    @Operation(summary = "Atualizar item", description = "Atualiza um item existente pertencente ao usuário informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item atualizado",
                    content = @Content(schema = @Schema(implementation = Item.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou item pertencente a outro usuário",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"O item não pertence a este usuário.\"}"))),
            @ApiResponse(responseCode = "404", description = "Item não encontrado")
    })
    public ResponseEntity<?> atualizar(@Parameter(description = "Identificador do item", example = "12") @PathVariable Long id,
                                       @Parameter(description = "Identificador do usuário proprietário", example = "1", required = true) @RequestParam Long userId,
                                       @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                               description = "Dados atualizados do item", required = true,
                                               content = @Content(schema = @Schema(implementation = Item.class)))
                                       @RequestBody Item item) {
        if (itemService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Item não encontrado."));
        }
        item.setId(id);
        try {
            return ResponseEntity.ok(itemService.salvar(userId, item));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isItemOwner(#id)")
    @Operation(summary = "Excluir item", description = "Remove o item do catálogo do usuário e das associações de inventário correspondentes.")
    @ApiResponse(responseCode = "204", description = "Item excluído")
    public ResponseEntity<Void> deletar(@Parameter(description = "Identificador do item", example = "12") @PathVariable Long id) {
        itemService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
