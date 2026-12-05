package br.pucminas.matriculas.dto;

import java.math.BigDecimal;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.StatusDisciplina;

public record DisciplinaResponse(String id, String codigo, String nome, int creditos, BigDecimal valor,
                                 String cursoId, String cursoNome, String professorId, String professorNome,
                                 int totalInscritos, int vagasRestantes, StatusDisciplina status) {

    public static DisciplinaResponse de(Disciplina d, String cursoNome, String professorNome) {
        return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor(),
                d.getCursoId(), cursoNome, d.getProfessorId(), professorNome, d.getTotalInscritos(),
                Math.max(0, Disciplina.MAX_ALUNOS - d.getTotalInscritos()), d.getStatus());
    }
}
