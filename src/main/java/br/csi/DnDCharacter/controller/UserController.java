package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.dto.DadosUsuario;
import br.csi.DnDCharacter.dto.UserRegistrationRequest;
import br.csi.DnDCharacter.dto.UserUpdateRequest;
import br.csi.DnDCharacter.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Usuários", description = "Cadastro e gerenciamento de contas")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Lista todas as contas cadastradas. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Lista retornada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DadosUsuario.class))))
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    public ResponseEntity<List<DadosUsuario>> listar() {
        return ResponseEntity.ok(userService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID", description = "Retorna os dados públicos de uma conta. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado",
                    content = @Content(schema = @Schema(implementation = DadosUsuario.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"Usuário não encontrado.\"}"))),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    })
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador do usuário", example = "1") @PathVariable Long id) {
        return userService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("erro", "Usuário não encontrado.")));
    }

    @PostMapping
    @Operation(summary = "Cadastrar usuário", description = "Cria uma conta pública com a role ROLE_USER. A senha é armazenada com BCrypt.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Conta criada",
                    content = @Content(schema = @Schema(implementation = DadosUsuario.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"E-mail já cadastrado.\"}")))
    })
    public ResponseEntity<?> criar(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.cadastrar(request));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Atualiza nome, e-mail e, opcionalmente, senha. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conta atualizada",
                    content = @Content(schema = @Schema(implementation = DadosUsuario.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já utilizado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    })
    public ResponseEntity<?> atualizar(
            @Parameter(description = "Identificador do usuário", example = "1") @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        try {
            return userService.atualizar(id, request)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("erro", "Usuário não encontrado.")));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário", description = "Remove a conta e os recursos associados. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Conta excluída"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "Identificador do usuário", example = "1") @PathVariable Long id) {
        userService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
