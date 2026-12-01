package br.ufc.quixada.arquitetura.mobisocial.user.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Locale;

/**
 * Perfil tarifário do passageiro no MobiSocial (conformidade C4 Nível 4).
 */
public enum TariffProfile {
    COMMON,
    STUDENT,
    SOCIAL;

    @JsonCreator
    public static TariffProfile fromValue(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "COMMON", "COMUM" -> COMMON;
            case "STUDENT", "ESTUDANTE" -> STUDENT;
            case "SOCIAL" -> SOCIAL;
            default -> throw new IllegalArgumentException("Perfil tarifário inválido: " + value);
        };
    }
}
