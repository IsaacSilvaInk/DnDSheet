package br.csi.DnDCharacter.controller;

import br.csi.DnDCharacter.dto.DadosTokenJWT;
import br.csi.DnDCharacter.dto.LoginRequest;
import br.csi.DnDCharacter.service.TokenServiceJWT;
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
public class AutenticacaoController {

    private final AuthenticationManager authenticationManager;
    private final TokenServiceJWT tokenService;

    public AutenticacaoController(AuthenticationManager authenticationManager, TokenServiceJWT tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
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
