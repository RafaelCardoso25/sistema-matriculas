package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Usuario;

/** Visão pública de um usuário: nunca inclui a senha. */
public record UsuarioResponse(String id, String nome, String login, String email, Perfil perfil,
                              String matricula, String cursoId, String titulacao) {

    public static UsuarioResponse de(Usuario u) {
        String matricula = null, cursoId = null, titulacao = null;
        if (u instanceof Aluno a) {
            matricula = a.getMatricula();
            cursoId = a.getCursoId();
        } else if (u instanceof Professor p) {
            titulacao = p.getTitulacao();
        }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getEmail(), u.getPerfil(),
                matricula, cursoId, titulacao);
    }
}
