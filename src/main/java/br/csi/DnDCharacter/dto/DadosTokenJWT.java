package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DadosTokenJWT", description = "Dados retornados após uma autenticação bem-sucedida")
public record DadosTokenJWT(
        @Schema(description = "Token JWT", example = "eyJhbGciOiJIUzI1NiJ9...") String token,
        @Schema(description = "Tipo de autenticação", example = "Bearer") String tokenType,
        @Schema(description = "Tempo de validade do token em segundos", example = "3600") long expiresIn) {
}
