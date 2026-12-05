package br.pucminas.matriculas.service;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.EventoCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final CurriculoRepository curriculoRepository;
    private final DisciplinaService disciplinaService;
    private final PeriodoMatriculaService periodoService;
    private final CobrancaService cobrancaService;
    private final MongoTemplate mongoTemplate;

    public MatriculaService(MatriculaRepository matriculaRepository, AlunoRepository alunoRepository,
                            CurriculoRepository curriculoRepository, DisciplinaService disciplinaService,
                            PeriodoMatriculaService periodoService, CobrancaService cobrancaService,
                            MongoTemplate mongoTemplate) {
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.curriculoRepository = curriculoRepository;
        this.disciplinaService = disciplinaService;
        this.periodoService = periodoService;
        this.cobrancaService = cobrancaService;
        this.mongoTemplate = mongoTemplate;
    }

    /** Disciplinas do currículo do curso do aluno no semestre do período aberto. */
    public List<DisciplinaResponse> disciplinasOfertadas(String alunoId) {
        PeriodoMatricula periodo = periodoAberto();
        Aluno aluno = aluno(alunoId);
        return curriculoRepository.findBySemestreAndCursoId(periodo.getSemestre(), aluno.getCursoId())
                .map(c -> disciplinaService.paraResponse(
                        List.copyOf(disciplinaService.mapaPorId(c.getDisciplinaIds()).values())).stream()
                        .sorted(Comparator.comparing(DisciplinaResponse::nome))
                        .toList())
                .orElse(List.of());
    }

    /**
     * Regras: período aberto; disciplina no currículo do curso do aluno; sem matrícula repetida;
     * no máximo 4 obrigatórias e 2 optativas por semestre; até 60 alunos por disciplina — ao
     * atingir 60 a disciplina fica LOTADA e as inscrições são encerradas. O incremento do
     * contador é atômico (findAndModify condicional), evitando ultrapassar o limite.
     */
    public Matricula matricular(String alunoId, String disciplinaId, TipoMatricula tipo) {
        PeriodoMatricula periodo = periodoAberto();
        String semestre = periodo.getSemestre();
        Aluno aluno = aluno(alunoId);

        Curriculo curriculo = curriculoRepository.findBySemestreAndCursoId(semestre, aluno.getCursoId())
                .orElseThrow(() -> new RegraNegocioException("Não há currículo do seu curso para " + semestre + "."));
        if (!curriculo.contem(disciplinaId)) {
            throw new RegraNegocioException("Disciplina não ofertada no currículo do seu curso neste semestre.");
        }
        if (matriculaRepository.existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus(alunoId, disciplinaId, semestre,
                StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Você já está matriculado nesta disciplina.");
        }
        long jaMatriculadas = matriculaRepository.countByAlunoIdAndSemestreAndTipoAndStatus(alunoId, semestre, tipo,
                StatusMatricula.ATIVA);
        if (jaMatriculadas >= tipo.getLimite()) {
            throw new RegraNegocioException("Limite de " + tipo.getLimite() + " disciplinas "
                    + (tipo == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas") + " atingido.");
        }

        Disciplina disciplina = mongoTemplate.findAndModify(
                query(where("_id").is(disciplinaId)
                        .and("status").is(StatusDisciplina.ABERTA)
                        .and("totalInscritos").lt(Disciplina.MAX_ALUNOS)),
                new Update().inc("totalInscritos", 1),
                FindAndModifyOptions.options().returnNew(true),
                Disciplina.class);
        if (disciplina == null) {
            throw new RegraNegocioException("Inscrições encerradas para esta disciplina (limite de "
                    + Disciplina.MAX_ALUNOS + " alunos atingido).");
        }
        if (!disciplina.possuiVagas()) {
            mongoTemplate.updateFirst(query(where("_id").is(disciplinaId)),
                    Update.update("status", StatusDisciplina.LOTADA), Disciplina.class);
        }

        Matricula matricula = matriculaRepository.save(new Matricula(alunoId, disciplinaId, semestre, tipo));
        cobrancaService.notificar(alunoId, semestre, EventoCobranca.MATRICULA);
        return matricula;
    }

    /** Cancela uma matrícula do próprio aluno durante o período; reabre a disciplina se estava lotada. */
    public void cancelar(String alunoId, String matriculaId) {
        PeriodoMatricula periodo = periodoAberto();
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .filter(m -> m.getAlunoId().equals(alunoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada."));
        if (!matricula.estaAtiva()) {
            throw new RegraNegocioException("Matrícula já cancelada.");
        }
        if (!matricula.getSemestre().equals(periodo.getSemestre())) {
            throw new RegraNegocioException("Só é possível cancelar matrículas do período em andamento.");
        }
        matricula.cancelar();
        matriculaRepository.save(matricula);

        mongoTemplate.updateFirst(query(where("_id").is(matricula.getDisciplinaId())),
                new Update().inc("totalInscritos", -1), Disciplina.class);
        mongoTemplate.updateFirst(query(where("_id").is(matricula.getDisciplinaId())
                        .and("status").is(StatusDisciplina.LOTADA)),
                Update.update("status", StatusDisciplina.ABERTA), Disciplina.class);

        cobrancaService.notificar(alunoId, matricula.getSemestre(), EventoCobranca.CANCELAMENTO);
    }

    public List<MatriculaResponse> listarDoAluno(String alunoId) {
        List<Matricula> matriculas = matriculaRepository.findByAlunoIdOrderByDataMatriculaDesc(alunoId);
        Map<String, Disciplina> disciplinas = disciplinaService.mapaPorId(
                matriculas.stream().map(Matricula::getDisciplinaId).distinct().toList());
        return matriculas.stream().map(m -> {
            Disciplina d = disciplinas.get(m.getDisciplinaId());
            return new MatriculaResponse(m.getId(), m.getSemestre(), m.getTipo(), m.getStatus(),
                    m.getDataMatricula(), m.getDisciplinaId(),
                    d == null ? null : d.getCodigo(), d == null ? "(removida)" : d.getNome(),
                    d == null ? null : d.getStatus());
        }).toList();
    }

    /**
     * Alunos com matrícula ativa na disciplina. Se {@code professorId} for informado, a disciplina
     * precisa ser dele (professor só vê as próprias turmas).
     */
    public List<UsuarioResponse> listarAlunosDaDisciplina(String disciplinaId, String professorId) {
        Disciplina d = disciplinaService.buscar(disciplinaId);
        if (professorId != null && !professorId.equals(d.getProfessorId())) {
            throw new RecursoNaoEncontradoException("Disciplina não encontrada entre as suas.");
        }
        List<String> alunoIds = matriculaRepository.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA)
                .stream().map(Matricula::getAlunoId).toList();
        return alunoRepository.buscarTodos(alunoIds).stream().map(UsuarioResponse::de).toList();
    }

    private PeriodoMatricula periodoAberto() {
        return periodoService.periodoAberto()
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrículas aberto."));
    }

    private Aluno aluno(String alunoId) {
        return alunoRepository.buscar(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
    }
}
