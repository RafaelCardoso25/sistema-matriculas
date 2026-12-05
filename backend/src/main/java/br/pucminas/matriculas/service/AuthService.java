package br.pucminas.matriculas.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.TokenResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.UsuarioRepository;
import br.pucminas.matriculas.security.TokenService;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository,
                       TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
    }

    /** Valida login e senha (BCrypt); lança AuthenticationException (401) se inválidos. */
    public TokenResponse login(String login, String senha) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(login, senha));
        Usuario usuario = usuarioRepository.findByLogin(login).orElseThrow();
        return new TokenResponse(tokenService.gerar(usuario), UsuarioResponse.de(usuario));
    }

    public UsuarioResponse me(String usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }
}
