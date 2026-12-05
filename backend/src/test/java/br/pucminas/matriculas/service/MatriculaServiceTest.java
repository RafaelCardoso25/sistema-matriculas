package br.pucminas.matriculas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.EventoCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

@ExtendWith(MockitoExtension.class)
class MatriculaServiceTest {

    private static final String SEM = "2027/1";

    @Mock MatriculaRepository matriculaRepository;
    @Mock AlunoRepository alunoRepository;
    @Mock CurriculoRepository curriculoRepository;
    @Mock DisciplinaService disciplinaService;
    @Mock PeriodoMatriculaService periodoService;
    @Mock CobrancaService cobrancaService;
    @Mock MongoTemplate mongoTemplate;

    @InjectMocks MatriculaService service;

    private Aluno aluno;

    @BeforeEach
    void setUp() {
        aluno = new Aluno("Bia", "bia", "hash", null, "1", "curso1");
        aluno.setId("a1");
    }

    private void periodoAbertoComCurriculo() {
        PeriodoMatricula p = new PeriodoMatricula(SEM, LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        when(periodoService.periodoAberto()).thenReturn(Optional.of(p));
        when(alunoRepository.buscar("a1")).thenReturn(Optional.of(aluno));
        when(curriculoRepository.findBySemestreAndCursoId(SEM, "curso1"))
                .thenReturn(Optional.of(new Curriculo(SEM, "curso1", List.of("d1"))));
    }

    private Disciplina disciplinaComInscritos(int n) {
        Disciplina d = new Disciplina("X1", "X", 4, null, "curso1", null);
        d.setId("d1");
        d.setTotalInscritos(n);
        return d;
    }

    @Test
    void semPeriodoAbertoNaoMatricula() {
        when(periodoService.periodoAberto()).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.matricular("a1", "d1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("período");
    }

    @Test
    void matriculaValidaNotificaCobranca() {
        periodoAbertoComCurriculo();
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(Disciplina.class))).thenReturn(disciplinaComInscritos(1));
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(i -> i.getArgument(0));

        Matricula m = service.matricular("a1", "d1", TipoMatricula.OBRIGATORIA);

        assertThat(m.getStatus()).isEqualTo(StatusMatricula.ATIVA);
        assertThat(m.getSemestre()).isEqualTo(SEM);
        verify(cobrancaService).notificar("a1", SEM, EventoCobranca.MATRICULA);
    }

    @Test
    void limiteDeQuatroObrigatorias() {
        periodoAbertoComCurriculo();
        when(matriculaRepository.countByAlunoIdAndSemestreAndTipoAndStatus("a1", SEM, TipoMatricula.OBRIGATORIA,
                StatusMatricula.ATIVA)).thenReturn(4L);

        assertThatThrownBy(() -> service.matricular("a1", "d1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("4");
        verify(cobrancaService, never()).notificar(any(), any(), any());
    }

    @Test
    void limiteDeDuasOptativas() {
        periodoAbertoComCurriculo();
        when(matriculaRepository.countByAlunoIdAndSemestreAndTipoAndStatus("a1", SEM, TipoMatricula.OPTATIVA,
                StatusMatricula.ATIVA)).thenReturn(2L);

        assertThatThrownBy(() -> service.matricular("a1", "d1", TipoMatricula.OPTATIVA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("2");
    }

    @Test
    void disciplinaLotadaRecusaInscricao() {
        periodoAbertoComCurriculo();
        // o findAndModify condicional (status ABERTA e totalInscritos < 60) não encontra a disciplina
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(Disciplina.class))).thenReturn(null);

        assertThatThrownBy(() -> service.matricular("a1", "d1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("60");
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void sexagesimoAlunoEncerraInscricoes() {
        periodoAbertoComCurriculo();
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(Disciplina.class))).thenReturn(disciplinaComInscritos(60));
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(i -> i.getArgument(0));

        service.matricular("a1", "d1", TipoMatricula.OBRIGATORIA);

        verify(mongoTemplate).updateFirst(any(Query.class), any(UpdateDefinition.class), eq(Disciplina.class));
    }

    @Test
    void disciplinaForaDoCurriculo() {
        periodoAbertoComCurriculo();
        assertThatThrownBy(() -> service.matricular("a1", "outra", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("currículo");
    }

    @Test
    void naoPermiteMatriculaDuplicada() {
        periodoAbertoComCurriculo();
        when(matriculaRepository.existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus("a1", "d1", SEM,
                StatusMatricula.ATIVA)).thenReturn(true);
        assertThatThrownBy(() -> service.matricular("a1", "d1", TipoMatricula.OPTATIVA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já está matriculado");
    }
}
