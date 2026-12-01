package br.ufc.quixada.arquitetura.mobisocial.user.dto;

import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import br.ufc.quixada.arquitetura.mobisocial.user.model.User;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        TariffProfile tariffProfile,
        Instant createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getTariffProfile(),
                user.getCreatedAt()
        );
    }
}
