package com.reservas_online.Aplicacao_Reservas.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reservas_online.Aplicacao_Reservas.model.Usuario;
import com.reservas_online.Aplicacao_Reservas.service.TokenAutenticacaoService;

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoApiController {

    private final TokenAutenticacaoService tokenService;

    public AutenticacaoApiController(TokenAutenticacaoService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody(required = false) LoginRequest request) {
        if (request == null || request.usuario() == null || request.usuario().isBlank()
                || request.senha() == null || request.senha().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Informe usuário e senha."));
        }

        return tokenService.autenticar(request.usuario(), request.senha())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("erro", "Usuário ou senha inválidos.")));
    }

    @GetMapping("/me")
    public UsuarioResponse me(@RequestAttribute("authenticatedUser") Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsuario(), usuario.getNome());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestAttribute("accessToken") String token) {
        tokenService.revogar(token);
        return ResponseEntity.noContent().build();
    }

    public record LoginRequest(String usuario, String senha) {
    }

    public record UsuarioResponse(Long id, String usuario, String nome) {
    }
}
