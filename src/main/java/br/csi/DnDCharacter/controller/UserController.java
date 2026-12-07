package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.model.User;
import br.csi.DnDCharacter.dto.LoginRequest;
import br.csi.DnDCharacter.service.UserService;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Usuários", description = "CRUD e autenticação de usuários")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Retorna todos os usuários cadastrados.")
    @ApiResponse(responseCode = "200", description = "Lista de usuários retornada",
            content = @Content(array = @ArraySchema(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class))))
    public ResponseEntity<List<User>> listar() {
        return ResponseEntity.ok(userService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID", description = "Busca uma conta pelo identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(example = "{\"erro\":\"Usuário não encontrado.\"}")))
    })
    public ResponseEntity<?> buscarPorId(@Parameter(description = "Identificador do usuário", example = "1") @PathVariable Long id) {
        return userService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Usuário não encontrado.")));
    }

    @PostMapping
    @Operation(summary = "Cadastrar usuário", description = "Cria uma conta que poderá possuir personagens, classes customizadas e itens.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(example = "{\"erro\":\"E-mail já cadastrado.\"}")))
    })
    public ResponseEntity<?> criar(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados da conta", required = true,
            content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class)))
            @RequestBody User user) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.salvar(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Atualiza os dados de uma conta existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(example = "{\"erro\":\"O nome é obrigatório.\"}"))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<?> atualizar(@Parameter(description = "Identificador do usuário", example = "1") @PathVariable Long id,
                                       @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                               description = "Novos dados da conta", required = true,
                                               content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class)))
                                       @RequestBody User user) {
        return userService.buscarPorId(id)
                .<ResponseEntity<?>>map(existing -> {
                    user.setId(id);
                    user.setCreatedAt(existing.getCreatedAt());
                    try {
                        return ResponseEntity.ok(userService.salvar(user));
                    } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
                    }
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", "Usuário não encontrado.")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário", description = "Exclui a conta e, conforme as regras do banco, os dados pertencentes a ela.")
    @ApiResponse(responseCode = "204", description = "Usuário excluído")
    public ResponseEntity<Void> deletar(@Parameter(description = "Identificador do usuário", example = "1") @PathVariable Long id) {
        userService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário", description = "Valida e-mail e senha e retorna a conta correspondente quando as credenciais são válidas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciais válidas",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = User.class))),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos",
                    content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(example = "{\"erro\":\"Credenciais inválidas.\"}")))
    })
    public ResponseEntity<?> login(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Credenciais da conta", required = true,
            content = @Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = LoginRequest.class)))
            @RequestBody LoginRequest credentials) {
        return userService.autenticar(credentials.getEmail(), credentials.getPassword())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "Credenciais inválidas.")));
    }
}
