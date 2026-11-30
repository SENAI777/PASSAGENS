package com.reservas_online.Aplicacao_Reservas;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.reservas_online.Aplicacao_Reservas.model.Usuario;
import com.reservas_online.Aplicacao_Reservas.repository.TokenAutenticacaoRepository;
import com.reservas_online.Aplicacao_Reservas.repository.UsuarioRepository;
import com.reservas_online.Aplicacao_Reservas.service.LoginService;
import com.reservas_online.Aplicacao_Reservas.service.TokenAutenticacaoService;

@DataJpaTest
@Import({LoginService.class, TokenAutenticacaoService.class})
class TokenAutenticacaoServiceTests {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenAutenticacaoRepository tokenRepository;

    @Autowired
    private TokenAutenticacaoService tokenService;

    @Test
    void emiteTokenValidoERevogaNoLogout() {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setUsuario("teste");
        novoUsuario.setSenha("senha");
        Usuario usuario = usuarioRepository.saveAndFlush(novoUsuario);

        var emitido = tokenService.autenticar("teste", "senha").orElseThrow();

        assertThat(emitido.token()).isNotBlank();
        assertThat(emitido.expiresAt()).isAfter(Instant.now());
        assertThat(tokenService.buscarUsuario(emitido.token()))
                .hasValueSatisfying(autenticado -> assertThat(autenticado.getId()).isEqualTo(usuario.getId()));

        tokenService.revogar(emitido.token());

        assertThat(tokenService.buscarUsuario(emitido.token())).isEmpty();
        assertThat(tokenRepository.count()).isZero();
    }

    @Test
    void rejeitaCredenciaisInvalidasSemCriarToken() {
        Usuario usuario = new Usuario();
        usuario.setUsuario("teste");
        usuario.setSenha("senha");
        usuarioRepository.saveAndFlush(usuario);

        assertThat(tokenService.autenticar("teste", "incorreta")).isEmpty();
        assertThat(tokenRepository.count()).isZero();
    }
}
