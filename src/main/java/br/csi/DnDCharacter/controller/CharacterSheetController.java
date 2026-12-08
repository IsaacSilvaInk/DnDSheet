package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.model.CharacterSheet;
import br.csi.DnDCharacter.service.CharacterSheetService;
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
@Tag(name = "Personagens", description = "CRUD de fichas de personagens")
@SecurityRequirement(name = "bearerAuth")
public class CharacterSheetController {

    @Autowired
    private CharacterSheetService characterSheetService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Listar personagens", description = "Retorna todas as fichas cadastradas.")
    @ApiResponse(responseCode = "200", description = "Lista de fichas retornada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CharacterSheet.class))))
    public ResponseEntity<List<CharacterSheet>> listar() {
        return ResponseEntity.ok(characterSheetService.listarTodos());
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCurrentUser(#userId)")
    @Operation(summary = "Listar personagens de um usuário", description = "Retorna as fichas pertencentes ao usuário informado.")
    @ApiResponse(responseCode = "200", description = "Lista de fichas retornada; lista vazia quando o usuário não possui personagens",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CharacterSheet.class))))
    public ResponseEntity<List<CharacterSheet>> listarPorUsuario(
            @Parameter(description = "Identificador do usuário proprietário", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(characterSheetService.listarPorUsuario(userId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCharacterOwner(#id)")
    @Operation(summary = "Buscar personagem por ID", description = "Retorna uma ficha específica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ficha encontrada",
                    content = @Content(schema = @Schema(implementation = CharacterSheet.class))),
            @ApiResponse(responseCode = "404", description = "Personagem não encontrado",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"Personagem não encontrado.\"}")))
    })
    public ResponseEntity<?> buscarPorId(@Parameter(description = "Identificador da ficha", example = "1") @PathVariable Long id) {
        return characterSheetService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Personagem não encontrado.")));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCurrentUser(#userId)")
    @Operation(summary = "Criar personagem", description = "Cria uma ficha para o usuário indicado. classId é opcional; se informado, a classe deve pertencer ao mesmo usuário.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ficha criada",
                    content = @Content(schema = @Schema(implementation = CharacterSheet.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos, usuário ou classe inexistente, ou classe pertencente a outro usuário",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"A raça do personagem é obrigatória.\"}")))
    })
    public ResponseEntity<?> criar(
                                   @Parameter(description = "Identificador do usuário proprietário", example = "1", required = true) @RequestParam Long userId,
                                   @Parameter(description = "Identificador opcional da classe do mesmo usuário", example = "2") @RequestParam(required = false) Long classId,
                                   @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                           description = "Dados da ficha. Os atributos são valores base; bônus da classe são calculados separadamente.",
                                           required = true,
                                           content = @Content(schema = @Schema(implementation = CharacterSheet.class)))
                                   @RequestBody CharacterSheet character) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(characterSheetService.salvar(userId, classId, character));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or (@resourceAuthorizationService.isCurrentUser(#userId) and @resourceAuthorizationService.isCharacterOwner(#id))")
    @Operation(summary = "Atualizar personagem", description = "Substitui os dados da ficha. A ficha e a classe informada devem pertencer ao usuário indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ficha atualizada",
                    content = @Content(schema = @Schema(implementation = CharacterSheet.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou ficha/classe não pertencente ao usuário",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"O personagem não pertence a este usuário.\"}"))),
            @ApiResponse(responseCode = "404", description = "Personagem não encontrado")
    })
    public ResponseEntity<?> atualizar(@Parameter(description = "Identificador da ficha", example = "1") @PathVariable Long id,
                                       @Parameter(description = "Identificador do usuário proprietário", example = "1", required = true) @RequestParam Long userId,
                                       @Parameter(description = "Identificador opcional da classe do mesmo usuário", example = "2") @RequestParam(required = false) Long classId,
                                       @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                               description = "Dados atualizados da ficha", required = true,
                                               content = @Content(schema = @Schema(implementation = CharacterSheet.class)))
                                       @RequestBody CharacterSheet character) {
        if (characterSheetService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Personagem não encontrado."));
        }
        character.setId(id);
        try {
            return ResponseEntity.ok(characterSheetService.salvar(userId, classId, character));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCharacterOwner(#id)")
    @Operation(summary = "Excluir personagem", description = "Remove a ficha e os itens associados ao inventário dela.")
    @ApiResponse(responseCode = "204", description = "Ficha excluída")
    public ResponseEntity<Void> deletar(@Parameter(description = "Identificador da ficha", example = "1") @PathVariable Long id) {
        characterSheetService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
