package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.dto.DadosTokenJWT;
import br.csi.DnDCharacter.dto.LoginRequest;
import br.csi.DnDCharacter.service.TokenServiceJWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping({"/api/auth", "/api/users"})
@Tag(name = "Autenticação", description = "Login e emissão de tokens JWT")
public class AutenticacaoController {

    private final AuthenticationManager authenticationManager;
    private final TokenServiceJWT tokenService;

    public AutenticacaoController(AuthenticationManager authenticationManager, TokenServiceJWT tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Autenticar usuário",
            description = "Valida o e-mail e a senha e retorna um token JWT Bearer. A conta precisa estar ativa.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciais válidas",
                    content = @Content(schema = @Schema(implementation = DadosTokenJWT.class))),
            @ApiResponse(responseCode = "400", description = "Corpo da requisição inválido",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"E-mail ou senha inválidos.\"}"))),
            @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"Credenciais inválidas.\"}")))
    })
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest credentials) {
        try {
            var authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(credentials.getEmail(), credentials.getPassword()));
            String token = tokenService.gerarToken((UserDetails) authentication.getPrincipal());
            return ResponseEntity.ok(new DadosTokenJWT(token, "Bearer", tokenService.getExpirationSeconds()));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Credenciais inválidas."));
        }
    }
}
