package com.reservas_online.Aplicacao_Reservas.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservas_online.Aplicacao_Reservas.model.TokenAutenticacao;
import com.reservas_online.Aplicacao_Reservas.model.Usuario;
import com.reservas_online.Aplicacao_Reservas.repository.TokenAutenticacaoRepository;

@Service
public class TokenAutenticacaoService {

    private static final Duration DURACAO_TOKEN = Duration.ofHours(24);

    private final LoginService loginService;
    private final TokenAutenticacaoRepository tokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public TokenAutenticacaoService(LoginService loginService,
                                    TokenAutenticacaoRepository tokenRepository) {
        this.loginService = loginService;
        this.tokenRepository = tokenRepository;
    }

    @Transactional
    public Optional<TokenEmitido> autenticar(String usuario, String senha) {
        return loginService.autenticar(usuario, senha)
                .map(autenticado -> emitirToken(autenticado));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuario(String token) {
        return tokenRepository.findByTokenHashAndExpiraEmAfter(hashToken(token), Instant.now())
                .map(TokenAutenticacao::getUsuario);
    }

    @Transactional
    public void revogar(String token) {
        tokenRepository.deleteByTokenHash(hashToken(token));
    }

    private TokenEmitido emitirToken(Usuario usuario) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiraEm = Instant.now().plus(DURACAO_TOKEN);

        tokenRepository.save(new TokenAutenticacao(hashToken(token), usuario, expiraEm));
        return new TokenEmitido(token, expiraEm, usuario.getUsuario());
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 não está disponível.", exception);
        }
    }

    public record TokenEmitido(String token, Instant expiresAt, String usuario) {
    }
}
