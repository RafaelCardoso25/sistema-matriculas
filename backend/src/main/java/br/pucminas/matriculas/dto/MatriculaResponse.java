package br.pucminas.matriculas.dto;

import java.time.LocalDateTime;

import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

public record MatriculaResponse(String id, String semestre, TipoMatricula tipo, StatusMatricula status,
                                LocalDateTime dataMatricula, String disciplinaId, String disciplinaCodigo,
                                String disciplinaNome, StatusDisciplina disciplinaStatus) {
}
