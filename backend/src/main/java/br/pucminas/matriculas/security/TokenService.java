package br.pucminas.matriculas.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.model.Usuario;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final long horasValidade;

    public TokenService(JwtEncoder encoder, @Value("${app.jwt.horas-validade:8}") long horasValidade) {
        this.encoder = encoder;
        this.horasValidade = horasValidade;
    }

    public String gerar(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("sistema-matriculas")
                .issuedAt(agora)
                .expiresAt(agora.plus(horasValidade, ChronoUnit.HOURS))
                .subject(usuario.getLogin())
                .claim("uid", usuario.getId())
                .claim("nome", usuario.getNome())
                .claim("roles", List.of(usuario.getPerfil().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
