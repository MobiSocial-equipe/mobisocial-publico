package br.ufc.quixada.arquitetura.mobisocial.ride.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class UserServiceClientTest {

    @Test
    void preservesForbiddenStatusFromUserService() {
        UUID passengerId = UUID.randomUUID();
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("http://users.example/api/v1/users/" + passengerId + "/tariff-profile"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        UserServiceClient client = new UserServiceClient(restClientBuilder, "http://users.example");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> client.getTariffProfile(passengerId, "Bearer token"));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        server.verify();
    }
}
