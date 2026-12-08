package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.model.CharacterClass;
import br.csi.DnDCharacter.service.CharacterClassService;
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
@RequestMapping("/api/classes")
@Tag(name = "Classes", description = "Classes customizadas e bônus de atributos")
@SecurityRequirement(name = "bearerAuth")
public class CharacterClassController {

    @Autowired
    private CharacterClassService characterClassService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Listar classes", description = "Retorna todas as classes customizadas cadastradas.")
    @ApiResponse(responseCode = "200", description = "Lista de classes retornada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CharacterClass.class))))
    public ResponseEntity<List<CharacterClass>> listar() {
        return ResponseEntity.ok(characterClassService.listarTodos());
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCurrentUser(#userId)")
    @Operation(summary = "Listar classes de um usuário", description = "Retorna as classes customizadas pertencentes ao usuário informado.")
    @ApiResponse(responseCode = "200", description = "Lista de classes retornada; lista vazia quando o usuário não possui classes",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CharacterClass.class))))
    public ResponseEntity<List<CharacterClass>> listarPorUsuario(
            @Parameter(description = "Identificador do usuário proprietário", example = "1") @PathVariable Long userId) {
        return ResponseEntity.ok(characterClassService.listarPorUsuario(userId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isClassOwner(#id)")
    @Operation(summary = "Buscar classe por ID", description = "Retorna os dados de uma classe, incluindo os bônus por atributo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Classe encontrada",
                    content = @Content(schema = @Schema(implementation = CharacterClass.class))),
            @ApiResponse(responseCode = "404", description = "Classe não encontrada",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"Classe não encontrada.\"}")))
    })
    public ResponseEntity<?> buscarPorId(@Parameter(description = "Identificador da classe", example = "2") @PathVariable Long id) {
        return characterClassService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Classe não encontrada.")));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isCurrentUser(#userId)")
    @Operation(summary = "Criar classe customizada", description = "Cria uma classe para o usuário e permite definir bônus para atributos. Os nomes dos atributos aceitos são strength, dexterity, constitution, intelligence, wisdom e charisma.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Classe criada",
                    content = @Content(schema = @Schema(implementation = CharacterClass.class))),
            @ApiResponse(responseCode = "400", description = "Usuário inexistente ou nome da classe inválido",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"O nome da classe é obrigatório.\"}")))
    })
    public ResponseEntity<?> criar(
            @Parameter(description = "Identificador do usuário proprietário", example = "1", required = true) @RequestParam Long userId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Classe e bônus de atributos", required = true,
                    content = @Content(schema = @Schema(implementation = CharacterClass.class)))
            @RequestBody CharacterClass characterClass) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(characterClassService.salvar(userId, characterClass));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or (@resourceAuthorizationService.isCurrentUser(#userId) and @resourceAuthorizationService.isClassOwner(#id))")
    @Operation(summary = "Atualizar classe", description = "Atualiza uma classe pertencente ao usuário, incluindo seus bônus de atributos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Classe atualizada",
                    content = @Content(schema = @Schema(implementation = CharacterClass.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou classe pertencente a outro usuário",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"A classe não pertence a este usuário.\"}"))),
            @ApiResponse(responseCode = "404", description = "Classe não encontrada")
    })
    public ResponseEntity<?> atualizar(@Parameter(description = "Identificador da classe", example = "2") @PathVariable Long id,
                                       @Parameter(description = "Identificador do usuário proprietário", example = "1", required = true) @RequestParam Long userId,
                                       @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                               description = "Dados atualizados da classe e seus bônus", required = true,
                                               content = @Content(schema = @Schema(implementation = CharacterClass.class)))
                                       @RequestBody CharacterClass characterClass) {
        if (characterClassService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Classe não encontrada."));
        }
        characterClass.setId(id);
        try {
            return ResponseEntity.ok(characterClassService.salvar(userId, characterClass));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @resourceAuthorizationService.isClassOwner(#id)")
    @Operation(summary = "Excluir classe", description = "Remove uma classe customizada. Personagens que a utilizavam ficam sem classe associada.")
    @ApiResponse(responseCode = "204", description = "Classe excluída")
    public ResponseEntity<Void> deletar(@Parameter(description = "Identificador da classe", example = "2") @PathVariable Long id) {
        characterClassService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
