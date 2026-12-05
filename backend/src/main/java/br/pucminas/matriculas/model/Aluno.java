package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
@TypeAlias("aluno")
public class Aluno extends Usuario {

    private String matricula;
    private String cursoId;

    public Aluno() {
        setPerfil(Perfil.ALUNO);
    }

    public Aluno(String nome, String login, String senha, String email, String matricula, String cursoId) {
        super(nome, login, senha, email, Perfil.ALUNO);
        this.matricula = matricula;
        this.cursoId = cursoId;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
