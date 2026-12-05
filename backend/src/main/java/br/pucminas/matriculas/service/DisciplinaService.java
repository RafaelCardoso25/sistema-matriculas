package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final ProfessorRepository professorRepository;
    private final MatriculaRepository matriculaRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, CursoRepository cursoRepository,
                             ProfessorRepository professorRepository, MatriculaRepository matriculaRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.professorRepository = professorRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public List<DisciplinaResponse> listar() {
        return paraResponse(disciplinaRepository.findAll());
    }

    public List<DisciplinaResponse> listarPorProfessor(String professorId) {
        return paraResponse(disciplinaRepository.findByProfessorIdOrderByNome(professorId));
    }

    public Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));
    }

    /** Cria a disciplina e a adiciona ao curso ("cada curso é constituído por diversas disciplinas"). */
    public DisciplinaResponse criar(DisciplinaRequest req) {
        if (disciplinaRepository.existsByCodigo(req.codigo())) {
            throw new RegraNegocioException("Já existe disciplina com o código " + req.codigo() + ".");
        }
        Curso curso = cursoOu422(req.cursoId());
        validarProfessor(req.professorId());
        Disciplina d = disciplinaRepository.save(new Disciplina(req.codigo(), req.nome(), req.creditos(),
                req.valor(), req.cursoId(), vazioParaNull(req.professorId())));
        curso.getDisciplinaIds().add(d.getId());
        cursoRepository.save(curso);
        return paraResponse(List.of(d)).getFirst();
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest req) {
        Disciplina d = buscar(id);
        validarProfessor(req.professorId());
        if (!d.getCursoId().equals(req.cursoId())) {
            Curso novo = cursoOu422(req.cursoId());
            cursoRepository.findById(d.getCursoId()).ifPresent(antigo -> {
                antigo.getDisciplinaIds().remove(d.getId());
                cursoRepository.save(antigo);
            });
            novo.getDisciplinaIds().add(d.getId());
            cursoRepository.save(novo);
        }
        d.setCodigo(req.codigo());
        d.setNome(req.nome());
        d.setCreditos(req.creditos());
        d.setValor(req.valor());
        d.setCursoId(req.cursoId());
        d.setProfessorId(vazioParaNull(req.professorId()));
        return paraResponse(List.of(disciplinaRepository.save(d))).getFirst();
    }

    public void excluir(String id) {
        Disciplina d = buscar(id);
        if (!matriculaRepository.findByDisciplinaIdAndStatus(id, StatusMatricula.ATIVA).isEmpty()) {
            throw new RegraNegocioException("Disciplina possui alunos matriculados e não pode ser excluída.");
        }
        cursoRepository.findById(d.getCursoId()).ifPresent(c -> {
            c.getDisciplinaIds().remove(id);
            cursoRepository.save(c);
        });
        disciplinaRepository.delete(d);
    }

    /** Enriquece as disciplinas com nome do curso e do professor. */
    public List<DisciplinaResponse> paraResponse(List<Disciplina> disciplinas) {
        Map<String, String> cursos = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome));
        Map<String, String> professores = professorRepository.listar().stream()
                .collect(Collectors.toMap(Professor::getId, Professor::getNome, (a, b) -> a));
        return disciplinas.stream()
                .map(d -> DisciplinaResponse.de(d, cursos.get(d.getCursoId()),
                        d.getProfessorId() == null ? null : professores.get(d.getProfessorId())))
                .toList();
    }

    public Map<String, Disciplina> mapaPorId(List<String> ids) {
        return disciplinaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
    }

    private Curso cursoOu422(String cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RegraNegocioException("Curso inexistente."));
    }

    private void validarProfessor(String professorId) {
        if (professorId != null && !professorId.isBlank() && professorRepository.buscar(professorId).isEmpty()) {
            throw new RegraNegocioException("Professor inexistente.");
        }
    }

    private static String vazioParaNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
