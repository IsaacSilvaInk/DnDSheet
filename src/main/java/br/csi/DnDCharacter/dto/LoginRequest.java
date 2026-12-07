package br.csi.DnDCharacter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LoginRequest", description = "Credenciais para autenticar um usuário")
public class LoginRequest {

    @Schema(description = "E-mail cadastrado", example = "jogador@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "Senha cadastrada", example = "senha-de-teste", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
