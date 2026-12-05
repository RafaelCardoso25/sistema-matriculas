package br.pucminas.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
@TypeAlias("secretaria")
public class Secretaria extends Usuario {

    private String setor;

    public Secretaria() {
        setPerfil(Perfil.SECRETARIA);
    }

    public Secretaria(String nome, String login, String senha, String email, String setor) {
        super(nome, login, senha, email, Perfil.SECRETARIA);
        this.setor = setor;
    }

    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }
}
