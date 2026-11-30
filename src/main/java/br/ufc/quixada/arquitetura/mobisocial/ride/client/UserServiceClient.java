package br.ufc.quixada.arquitetura.mobisocial.ride.client;

import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Cliente HTTP para integração com o Serviço de Usuários (C4 Nível 3).
 * Consulta o perfil tarifário do passageiro (COMUM, ESTUDANTE, SOCIAL).
 */
@Component
public class UserServiceClient {

    /**
     * Consulta o perfil tarifário do passageiro no Serviço de Usuários.
     *
     * @param passengerId ID do passageiro
     * @param jwt Token JWT do passageiro
     * @return Perfil tarifário do passageiro
     */
    public TariffProfile getTariffProfile(UUID passengerId, String jwt) {
        // TODO: Integrar chamada HTTP real (RestClient/WebClient) com o PR do Serviço de Usuários + SecurityConfig/OAuth2ResourceServer
        if (passengerId == null) {
            return TariffProfile.COMMON;
        }
        return TariffProfile.COMMON;
    }
}
