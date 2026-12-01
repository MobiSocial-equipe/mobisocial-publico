package br.ufc.quixada.arquitetura.mobisocial.user.dto;

import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import java.util.UUID;

public record TariffProfileResponse(UUID userId, TariffProfile tariffProfile) {
}
