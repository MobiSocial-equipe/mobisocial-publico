package br.ufc.quixada.arquitetura.mobisocial.user.controller;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.AuthResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.LoginRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controladora REST para autenticação e emissão de tokens JWT ({@code /api/{version}/auth}, RF01, C4 Nível 3).
 */
@RestController
@RequestMapping("/api/{version}/auth")
@Tag(name = "Autenticação", description = "Endpoints de autenticação e emissão de tokens JWT do Serviço de Usuários")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(path = "/login", version = "1.0")
    @Operation(
            summary = "Autenticar usuário e gerar token JWT (v1)",
            description = "Valida e-mail e senha cadastrados no Serviço de Usuários e retorna um token JWT Bearer com o perfil tarifário do passageiro.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de login inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos", content = @Content)
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
