package br.ufc.quixada.arquitetura.mobisocial.user.dto;

import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import jakarta.validation.constraints.NotNull;

public record UpdateTariffProfileRequest(@NotNull TariffProfile tariffProfile) {
}
