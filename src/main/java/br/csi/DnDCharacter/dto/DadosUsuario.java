package br.csi.DnDCharacter.dto;

import java.time.LocalDateTime;

public record DadosUsuario(
        Long id,
        String name,
        String email,
        String role,
        Boolean active,
        LocalDateTime createdAt) {
}
