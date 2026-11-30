package br.ufc.quixada.arquitetura.mobisocial.user.service;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.CreateUserRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import br.ufc.quixada.arquitetura.mobisocial.user.model.User;
import br.ufc.quixada.arquitetura.mobisocial.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void registersNormalizedUserWithHashedPasswordAndCommonProfileByDefault() {
        UserService service = new UserService(userRepository, passwordEncoder);
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(false);
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.register(new CreateUserRequest(" Ana Silva ", " Ana@Example.com ", "password123", null));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertEquals("Ana Silva", saved.getName());
        assertEquals("ana@example.com", saved.getEmail());
        assertFalse(saved.getPasswordHash().equals("password123"));
        assertTrue(passwordEncoder.matches("password123", saved.getPasswordHash()));
        assertEquals(TariffProfile.COMMON, saved.getTariffProfile());
        assertEquals(saved.getId(), response.id());
    }

    @Test
    void rejectsDuplicateEmailWithConflict() {
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(true);
        UserService service = new UserService(userRepository, passwordEncoder);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.register(new CreateUserRequest("Ana", "ana@example.com", "password123", TariffProfile.STUDENT))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void rejectsPasswordsThatExceedBcryptUtf8Limit() {
        UserService service = new UserService(userRepository, passwordEncoder);
        String password = "😀".repeat(20);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.register(new CreateUserRequest("Ana", "ana@example.com", password, TariffProfile.STUDENT))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void acceptsPortugueseTariffProfileAliases() {
        assertEquals(TariffProfile.COMMON, TariffProfile.fromValue("COMUM"));
        assertEquals(TariffProfile.STUDENT, TariffProfile.fromValue("ESTUDANTE"));
    }

}
