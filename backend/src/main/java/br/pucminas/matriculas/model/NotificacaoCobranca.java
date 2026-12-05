package br.pucminas.matriculas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Mensagem enviada ao sistema de cobranças com a situação atual do aluno no semestre. */
@Document(collection = "notificacoes_cobranca")
public class NotificacaoCobranca {

    @Id
    private String id;
    private String alunoId;
    private String semestre;
    private List<String> disciplinaIds;
    private BigDecimal valorTotal;
    private EventoCobranca evento;
    private LocalDateTime dataEnvio;

    public NotificacaoCobranca() {
    }

    public NotificacaoCobranca(String alunoId, String semestre, List<String> disciplinaIds,
                               BigDecimal valorTotal, EventoCobranca evento) {
        this.alunoId = alunoId;
        this.semestre = semestre;
        this.disciplinaIds = disciplinaIds;
        this.valorTotal = valorTotal;
        this.evento = evento;
        this.dataEnvio = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) { this.disciplinaIds = disciplinaIds; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public EventoCobranca getEvento() { return evento; }
    public void setEvento(EventoCobranca evento) { this.evento = evento; }
    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }
}
