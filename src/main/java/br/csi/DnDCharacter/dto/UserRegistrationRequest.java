package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "UserRegistrationRequest", description = "Dados para criar uma nova conta")
public record UserRegistrationRequest(
        @NotBlank @Size(max = 100)
        @Schema(description = "Nome de exibição", example = "Aria Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @NotBlank @Email @Size(max = 255)
        @Schema(description = "E-mail único da conta", example = "aria@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @NotBlank @Size(min = 8)
        @Schema(description = "Senha; mínimo de 8 caracteres e máximo de 72 bytes UTF-8", example = "senha-de-teste", requiredMode = Schema.RequiredMode.REQUIRED)
        String password) {
}
