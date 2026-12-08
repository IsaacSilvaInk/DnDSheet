package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "UserUpdateRequest", description = "Dados para atualizar uma conta")
public record UserUpdateRequest(
        @NotBlank @Size(max = 100)
        @Schema(description = "Novo nome de exibição", example = "Aria Ventobravo", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @NotBlank @Email @Size(max = 255)
        @Schema(description = "Novo e-mail único", example = "aria.nova@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @Size(min = 8)
        @Schema(description = "Nova senha; informe somente para alterar a senha", example = "nova-senha-123")
        String password) {
}
