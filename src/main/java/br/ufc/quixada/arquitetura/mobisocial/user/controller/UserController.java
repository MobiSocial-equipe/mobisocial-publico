package br.ufc.quixada.arquitetura.mobisocial.user.controller;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.CreateUserRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.TariffProfileResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.UpdateTariffProfileRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.UserResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.service.UserService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @GetMapping("/{userId}")
    public UserResponse getUser(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt) {
        requireOwnAccount(userId, jwt);
        return userService.getUser(userId);
    }

    @GetMapping("/{userId}/tariff-profile")
    public TariffProfileResponse getTariffProfile(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt) {
        requireOwnAccount(userId, jwt);
        return userService.getTariffProfile(userId);
    }

    @PatchMapping("/{userId}/tariff-profile")
    public TariffProfileResponse updateTariffProfile(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateTariffProfileRequest request) {
        requireOwnAccount(userId, jwt);
        return userService.updateTariffProfile(userId, request);
    }

    private void requireOwnAccount(UUID userId, Jwt jwt) {
        if (jwt == null || !userId.toString().equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido somente ao próprio usuário.");
        }
    }
}
