package br.csi.DnDCharacter.dto;

public record DadosTokenJWT(String token, String tokenType, long expiresIn) {
}
