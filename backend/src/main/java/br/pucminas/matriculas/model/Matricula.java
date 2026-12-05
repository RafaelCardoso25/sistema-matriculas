package br.pucminas.matriculas.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "matriculas")
public class Matricula {

    @Id
    private String id;
    private String alunoId;
    private String disciplinaId;
    private String semestre;
    private TipoMatricula tipo;
    private StatusMatricula status = StatusMatricula.ATIVA;
    private LocalDateTime dataMatricula;
    private LocalDateTime dataCancelamento;

    public Matricula() {
    }

    public Matricula(String alunoId, String disciplinaId, String semestre, TipoMatricula tipo) {
        this.alunoId = alunoId;
        this.disciplinaId = disciplinaId;
        this.semestre = semestre;
        this.tipo = tipo;
        this.dataMatricula = LocalDateTime.now();
    }

    public void cancelar() {
        this.status = StatusMatricula.CANCELADA;
        this.dataCancelamento = LocalDateTime.now();
    }

    public boolean estaAtiva() {
        return status == StatusMatricula.ATIVA;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public TipoMatricula getTipo() { return tipo; }
    public void setTipo(TipoMatricula tipo) { this.tipo = tipo; }
    public StatusMatricula getStatus() { return status; }
    public void setStatus(StatusMatricula status) { this.status = status; }
    public LocalDateTime getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDateTime dataMatricula) { this.dataMatricula = dataMatricula; }
    public LocalDateTime getDataCancelamento() { return dataCancelamento; }
    public void setDataCancelamento(LocalDateTime dataCancelamento) { this.dataCancelamento = dataCancelamento; }
}
