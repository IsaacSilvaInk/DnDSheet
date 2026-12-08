package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.dto.DadosUsuario;
import br.csi.DnDCharacter.dto.UserRegistrationRequest;
import br.csi.DnDCharacter.dto.UserUpdateRequest;
import br.csi.DnDCharacter.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<DadosUsuario>> listar() {
        return ResponseEntity.ok(userService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        return userService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("erro", "Usuário não encontrado.")));
    }

    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.cadastrar(request));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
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
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        userService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
