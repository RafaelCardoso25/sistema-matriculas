package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
@TypeAlias("professor")
public class Professor extends Usuario {

    private String titulacao;

    public Professor() {
        setPerfil(Perfil.PROFESSOR);
    }

    public Professor(String nome, String login, String senha, String email, String titulacao) {
        super(nome, login, senha, email, Perfil.PROFESSOR);
        this.titulacao = titulacao;
    }

    public String getTitulacao() { return titulacao; }
    public void setTitulacao(String titulacao) { this.titulacao = titulacao; }
}
