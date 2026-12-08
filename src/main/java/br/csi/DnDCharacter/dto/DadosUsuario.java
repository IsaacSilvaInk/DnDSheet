package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(name = "DadosUsuario", description = "Dados públicos de uma conta; não inclui senha")
public record DadosUsuario(
        @Schema(description = "Identificador do usuário", example = "1") Long id,
        @Schema(description = "Nome de exibição", example = "Aria Silva") String name,
        @Schema(description = "E-mail da conta", example = "aria@example.com") String email,
        @Schema(description = "Permissão da conta", example = "ROLE_USER", allowableValues = {"ROLE_USER", "ROLE_ADMIN"}) String role,
        @Schema(description = "Indica se a conta está ativa", example = "true") Boolean active,
        @Schema(description = "Data de criação da conta", example = "2026-12-08T17:00:00") LocalDateTime createdAt) {
}
