package br.pucminas.matriculas.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** Extrai do JWT o id do usuário autenticado. */
public final class UsuarioLogado {

    private UsuarioLogado() {
    }

    public static String id(Jwt jwt) {
        return jwt.getClaimAsString("uid");
    }
}
