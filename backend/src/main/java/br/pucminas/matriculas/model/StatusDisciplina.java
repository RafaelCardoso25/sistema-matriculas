package br.pucminas.matriculas.model;

public enum StatusDisciplina {
    /** Recebendo inscrições durante o período de matrículas. */
    ABERTA,
    /** Atingiu 60 alunos: inscrições encerradas. */
    LOTADA,
    /** Período encerrado com pelo menos 3 alunos: vai ocorrer no semestre seguinte. */
    ATIVA,
    /** Período encerrado com menos de 3 alunos. */
    CANCELADA
}
