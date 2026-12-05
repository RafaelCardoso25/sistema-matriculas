package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.EventoCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.StatusPeriodo;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;

@Service
public class PeriodoMatriculaService {

    private final PeriodoMatriculaRepository periodoRepository;
    private final CurriculoRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final CobrancaService cobrancaService;
    private final Clock clock;

    public PeriodoMatriculaService(PeriodoMatriculaRepository periodoRepository, CurriculoRepository curriculoRepository,
                                   DisciplinaRepository disciplinaRepository, MatriculaRepository matriculaRepository,
                                   CobrancaService cobrancaService, Clock clock) {
        this.periodoRepository = periodoRepository;
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.cobrancaService = cobrancaService;
        this.clock = clock;
    }

    public List<PeriodoMatricula> listar() {
        return periodoRepository.findAllByOrderByDataInicioDesc();
    }

    /** Período não encerrado cuja data de hoje está entre início e fim. */
    public Optional<PeriodoMatricula> periodoAberto() {
        LocalDate hoje = LocalDate.now(clock);
        return periodoRepository.findFirstByStatusOrderByDataInicioDesc(StatusPeriodo.ABERTO)
                .filter(p -> p.estaAberto(hoje));
    }

    /**
     * Abre o período de matrículas de um semestre. As disciplinas ofertadas nos currículos do
     * semestre voltam a receber inscrições (status ABERTA, contador zerado).
     */
    public PeriodoMatricula abrir(PeriodoRequest req) {
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw new RegraNegocioException("A data de fim deve ser posterior à de início.");
        }
        if (periodoRepository.findFirstByStatusOrderByDataInicioDesc(StatusPeriodo.ABERTO).isPresent()) {
            throw new RegraNegocioException("Já existe um período de matrículas aberto. Encerre-o antes.");
        }
        List<Curriculo> curriculos = curriculoRepository.findBySemestre(req.semestre());
        if (curriculos.isEmpty()) {
            throw new RegraNegocioException("Gere o currículo do semestre " + req.semestre() + " antes de abrir o período.");
        }
        List<Disciplina> ofertadas = disciplinaRepository.findAllById(disciplinasDos(curriculos));
        for (Disciplina d : ofertadas) {
            d.setStatus(StatusDisciplina.ABERTA);
            d.setTotalInscritos(matriculaRepository
                    .findByDisciplinaIdAndSemestreAndStatus(d.getId(), req.semestre(), StatusMatricula.ATIVA).size());
        }
        disciplinaRepository.saveAll(ofertadas);
        return periodoRepository.save(new PeriodoMatricula(req.semestre(), req.dataInicio(), req.dataFim()));
    }

    /**
     * Encerra o período: disciplinas com pelo menos 3 inscritos ficam ATIVAS; as demais são
     * CANCELADAS e suas matrículas canceladas. O sistema de cobranças recebe a situação final
     * de cada aluno do semestre.
     */
    public PeriodoMatricula encerrar(String periodoId) {
        PeriodoMatricula periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período não encontrado."));
        if (periodo.getStatus() == StatusPeriodo.ENCERRADO) {
            throw new RegraNegocioException("Período já encerrado.");
        }
        String semestre = periodo.getSemestre();
        List<Disciplina> ofertadas = disciplinaRepository
                .findAllById(disciplinasDos(curriculoRepository.findBySemestre(semestre)));

        for (Disciplina d : ofertadas) {
            List<Matricula> ativas = matriculaRepository
                    .findByDisciplinaIdAndSemestreAndStatus(d.getId(), semestre, StatusMatricula.ATIVA);
            d.setTotalInscritos(ativas.size());
            if (d.atingiuMinimo()) {
                d.setStatus(StatusDisciplina.ATIVA);
            } else {
                d.setStatus(StatusDisciplina.CANCELADA);
                ativas.forEach(Matricula::cancelar);
                matriculaRepository.saveAll(ativas);
                d.setTotalInscritos(0);
            }
        }
        disciplinaRepository.saveAll(ofertadas);

        periodo.setStatus(StatusPeriodo.ENCERRADO);
        periodoRepository.save(periodo);

        Set<String> alunos = new HashSet<>();
        matriculaRepository.findBySemestre(semestre).forEach(m -> alunos.add(m.getAlunoId()));
        alunos.forEach(alunoId -> cobrancaService.notificar(alunoId, semestre, EventoCobranca.ENCERRAMENTO_PERIODO));
        return periodo;
    }

    private static List<String> disciplinasDos(List<Curriculo> curriculos) {
        Set<String> ids = new LinkedHashSet<>();
        curriculos.forEach(c -> ids.addAll(c.getDisciplinaIds()));
        return List.copyOf(ids);
    }
}
