package br.ufc.quixada.arquitetura.mobisocial.ride.client;

import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.TariffProfileResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * Cliente HTTP para integração com o Serviço de Usuários (C4 Nível 3).
 * Consulta o perfil tarifário do passageiro (COMUM, ESTUDANTE, SOCIAL).
 */
@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${mobisocial.user-service.base-url:http://localhost:8080}") String baseUrl) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * Consulta o perfil tarifário do passageiro no Serviço de Usuários.
     *
     * @param passengerId ID do passageiro
     * @param jwt Token JWT do passageiro
     * @return Perfil tarifário do passageiro
     */
    public TariffProfile getTariffProfile(UUID passengerId, String jwt) {
        if (passengerId == null || jwt == null || jwt.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID do passageiro e token JWT são obrigatórios.");
        }

        TariffProfileResponse response;
        try {
            response = restClient.get()
                    .uri("/api/v1/users/{userId}/tariff-profile", passengerId)
                    .header("Authorization", jwt)
                    .retrieve()
                    .body(TariffProfileResponse.class);
        } catch (RestClientResponseException exception) {
            throw new ResponseStatusException(
                    exception.getStatusCode(),
                    "Falha ao consultar o perfil tarifário no Serviço de Usuários.",
                    exception);
        }
        if (response == null || !passengerId.equals(response.userId()) || response.tariffProfile() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta inválida do Serviço de Usuários.");
        }
        return response.tariffProfile();
    }
}
