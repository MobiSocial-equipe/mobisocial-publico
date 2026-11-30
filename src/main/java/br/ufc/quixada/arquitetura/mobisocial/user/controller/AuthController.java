package br.ufc.quixada.arquitetura.mobisocial.user.controller;

import br.ufc.quixada.arquitetura.mobisocial.user.dto.AuthResponse;
import br.ufc.quixada.arquitetura.mobisocial.user.dto.LoginRequest;
import br.ufc.quixada.arquitetura.mobisocial.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
