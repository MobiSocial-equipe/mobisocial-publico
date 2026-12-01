package br.ufc.quixada.arquitetura.mobisocial.user.service;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.LoginRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import br.ufc.quixada.arquitetura.mobisocial.user.model.User;
import br.ufc.quixada.arquitetura.mobisocial.user.repository.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private static final String JWT_SECRET = "test-only-signing-key-with-at-least-32-bytes";

    @Test
    void loginIssuesSignedJwtWithUserIdentityAndTariffClaim() {
        UUID userId = UUID.randomUUID();
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        User user = new User(userId, "Ana", "ana@example.com", passwordEncoder.encode("password123"), TariffProfile.STUDENT);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(user));
        SecretKeySpec key = new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        AuthService authService = new AuthService(userRepository, passwordEncoder, encoder, java.time.Duration.ofHours(1));

        var response = authService.login(new LoginRequest(" ANA@Example.com ", "password123"));
        var decoded = decoder.decode(response.accessToken());

        assertEquals("Bearer", response.tokenType());
        assertEquals(userId.toString(), decoded.getSubject());
        assertEquals("STUDENT", decoded.getClaimAsString("tariffProfile"));
    }

    @Test
    void loginRejectsInvalidCredentials() {
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("ana@example.com")).thenReturn(Optional.empty());
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        SecretKeySpec key = new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        AuthService authService = new AuthService(userRepository, passwordEncoder, encoder, java.time.Duration.ofHours(1));

        assertThrows(
                ResponseStatusException.class,
                () -> authService.login(new LoginRequest("ana@example.com", "wrong-password"))
        );
    }
}
