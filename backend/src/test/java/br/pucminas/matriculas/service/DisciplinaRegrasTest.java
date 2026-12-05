package br.pucminas.matriculas.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusPeriodo;

class DisciplinaRegrasTest {

    @Test
    void minimoDeTresAlunosParaAtivar() {
        Disciplina d = new Disciplina();
        d.setTotalInscritos(2);
        assertThat(d.atingiuMinimo()).isFalse();
        d.setTotalInscritos(3);
        assertThat(d.atingiuMinimo()).isTrue();
    }

    @Test
    void maximoDeSessentaAlunos() {
        Disciplina d = new Disciplina();
        d.setTotalInscritos(59);
        assertThat(d.possuiVagas()).isTrue();
        d.setTotalInscritos(60);
        assertThat(d.possuiVagas()).isFalse();
    }

    @Test
    void periodoAbertoSomenteDentroDasDatas() {
        LocalDate hoje = LocalDate.of(2027, 1, 10);
        PeriodoMatricula p = new PeriodoMatricula("2027/1", LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 20));
        assertThat(p.estaAberto(hoje)).isTrue();
        assertThat(p.estaAberto(LocalDate.of(2027, 1, 21))).isFalse();
        p.setStatus(StatusPeriodo.ENCERRADO);
        assertThat(p.estaAberto(hoje)).isFalse();
    }
}
