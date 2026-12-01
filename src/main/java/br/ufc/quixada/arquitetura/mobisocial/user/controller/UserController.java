package br.ufc.quixada.arquitetura.mobisocial.user.controller;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.CreateUserRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.TariffProfileResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.UpdateTariffProfileRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.UserResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controladora REST para cadastro de usuários e consulta de perfis tarifários ({@code /api/{version}/users}, RF01, C4 Nível 3).
 */
@RestController
@RequestMapping("/api/{version}/users")
@Tag(name = "Usuários", description = "Endpoints para cadastro de usuários e gerenciamento de perfis tarifários (COMMON, STUDENT, SOCIAL)")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(version = "1.0")
    @Operation(
            summary = "Cadastrar novo usuário (v1)",
            description = "Registra um novo passageiro ou motorista no schema users com hash BCrypt e perfil tarifário (padrão COMMON).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Já existe um usuário cadastrado com este e-mail", content = @Content)
    })
    public ResponseEntity<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @GetMapping(path = "/{userId}", version = "1.0")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Buscar usuário por ID (v1)",
            description = "Retorna os dados públicos do usuário autenticado a partir do seu UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso permitido somente ao próprio usuário", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    })
    public UserResponse getUser(
            @Parameter(description = "UUID do usuário") @PathVariable UUID userId,
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        requireOwnAccount(userId, jwt);
        return userService.getUser(userId);
    }

    @GetMapping(path = "/{userId}/tariff-profile", version = "1.0")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Consultar perfil tarifário do usuário (v1)",
            description = "Retorna o perfil tarifário vigente do usuário (COMMON, STUDENT ou SOCIAL), utilizado também pelo Serviço de Rotas e Corridas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil tarifário retornado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso permitido somente ao próprio usuário", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    })
    public TariffProfileResponse getTariffProfile(
            @Parameter(description = "UUID do usuário") @PathVariable UUID userId,
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        requireOwnAccount(userId, jwt);
        return userService.getTariffProfile(userId);
    }

    @PatchMapping(path = "/{userId}/tariff-profile", version = "1.0")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Atualizar perfil tarifário do usuário (v1)",
            description = "Atualiza o perfil tarifário (COMMON, STUDENT ou SOCIAL) do usuário autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil tarifário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Perfil tarifário inválido", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso permitido somente ao próprio usuário", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    })
    public TariffProfileResponse updateTariffProfile(
            @Parameter(description = "UUID do usuário") @PathVariable UUID userId,
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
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
