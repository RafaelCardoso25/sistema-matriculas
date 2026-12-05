package br.pucminas.matriculas.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** Disciplinas de um curso ofertadas em um semestre — gerado pela secretaria. */
@Document(collection = "curriculos")
@CompoundIndex(name = "semestre_curso", def = "{'semestre': 1, 'cursoId': 1}", unique = true)
public class Curriculo {

    @Id
    private String id;
    private String semestre;
    private String cursoId;
    private List<String> disciplinaIds = new ArrayList<>();

    public Curriculo() {
    }

    public Curriculo(String semestre, String cursoId, List<String> disciplinaIds) {
        this.semestre = semestre;
        this.cursoId = cursoId;
        this.disciplinaIds = new ArrayList<>(disciplinaIds);
    }

    public boolean contem(String disciplinaId) {
        return disciplinaIds.contains(disciplinaId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) { this.disciplinaIds = disciplinaIds; }
}
