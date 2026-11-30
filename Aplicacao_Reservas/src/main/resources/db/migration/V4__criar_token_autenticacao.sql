CREATE TABLE token_autenticacao (
    id_token    BIGINT       NOT NULL AUTO_INCREMENT,
    token_hash  CHAR(64)     NOT NULL,
    id_usuario  INT          NOT NULL,
    expira_em   TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id_token),
    UNIQUE KEY uk_token_autenticacao_hash (token_hash),
    KEY idx_token_autenticacao_usuario (id_usuario),
    CONSTRAINT fk_token_autenticacao_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
