package com.reservas_online.Aplicacao_Reservas.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.reservas_online.Aplicacao_Reservas.model.TokenAutenticacao;

public interface TokenAutenticacaoRepository extends JpaRepository<TokenAutenticacao, Long> {
    @EntityGraph(attributePaths = "usuario")
    Optional<TokenAutenticacao> findByTokenHashAndExpiraEmAfter(String tokenHash, Instant instante);

    long deleteByTokenHash(String tokenHash);
}
