package br.ufc.quixada.arquitetura.mobisocial.user.service;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.CreateUserRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.TariffProfileResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.UpdateTariffProfileRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.UserResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import br.ufc.quixada.arquitetura.mobisocial.user.model.User;
import br.ufc.quixada.arquitetura.mobisocial.user.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(CreateUserRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve ter no máximo 72 bytes em UTF-8.");
        }
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário cadastrado com este e-mail.");
        }

        User user = new User(
                UUID.randomUUID(),
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.tariffProfile() == null ? TariffProfile.COMMON : request.tariffProfile()
        );
        try {
            return UserResponse.fromEntity(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário cadastrado com este e-mail.", exception);
        }
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(UUID userId) {
        return UserResponse.fromEntity(findUser(userId));
    }

    @Transactional(readOnly = true)
    public TariffProfileResponse getTariffProfile(UUID userId) {
        User user = findUser(userId);
        return new TariffProfileResponse(user.getId(), user.getTariffProfile());
    }

    @Transactional
    public TariffProfileResponse updateTariffProfile(UUID userId, UpdateTariffProfileRequest request) {
        User user = findUser(userId);
        user.setTariffProfile(request.tariffProfile());
        User saved = userRepository.save(user);
        return new TariffProfileResponse(saved.getId(), saved.getTariffProfile());
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
