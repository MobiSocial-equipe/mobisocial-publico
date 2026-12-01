package br.ufc.quixada.arquitetura.mobisocial.user.dto;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt) {
}
