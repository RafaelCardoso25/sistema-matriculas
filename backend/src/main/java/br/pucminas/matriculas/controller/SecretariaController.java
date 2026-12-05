package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.NotificacaoCobranca;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.service.CobrancaService;
import br.pucminas.matriculas.service.CurriculoService;
import br.pucminas.matriculas.service.CursoService;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import br.pucminas.matriculas.service.UsuarioService;
import jakarta.validation.Valid;

/** Funcionalidades da secretaria (acesso restrito ao perfil SECRETARIA em SecurityConfig). */
@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final CursoService cursoService;
    private final DisciplinaService disciplinaService;
    private final UsuarioService usuarioService;
    private final CurriculoService curriculoService;
    private final PeriodoMatriculaService periodoService;
    private final MatriculaService matriculaService;
    private final CobrancaService cobrancaService;

    public SecretariaController(CursoService cursoService, DisciplinaService disciplinaService,
                                UsuarioService usuarioService, CurriculoService curriculoService,
                                PeriodoMatriculaService periodoService, MatriculaService matriculaService,
                                CobrancaService cobrancaService) {
        this.cursoService = cursoService;
        this.disciplinaService = disciplinaService;
        this.usuarioService = usuarioService;
        this.curriculoService = curriculoService;
        this.periodoService = periodoService;
        this.matriculaService = matriculaService;
        this.cobrancaService = cobrancaService;
    }

    // ----- cursos -----
    @GetMapping("/cursos")
    public List<Curso> cursos() { return cursoService.listar(); }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public Curso criarCurso(@Valid @RequestBody CursoRequest req) { return cursoService.criar(req); }

    @PutMapping("/cursos/{id}")
    public Curso atualizarCurso(@PathVariable String id, @Valid @RequestBody CursoRequest req) {
        return cursoService.atualizar(id, req);
    }

    @DeleteMapping("/cursos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirCurso(@PathVariable String id) { cursoService.excluir(id); }

    // ----- disciplinas -----
    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disciplinas() { return disciplinaService.listar(); }

    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaResponse criarDisciplina(@Valid @RequestBody DisciplinaRequest req) {
        return disciplinaService.criar(req);
    }

    @PutMapping("/disciplinas/{id}")
    public DisciplinaResponse atualizarDisciplina(@PathVariable String id, @Valid @RequestBody DisciplinaRequest req) {
        return disciplinaService.atualizar(id, req);
    }

    @DeleteMapping("/disciplinas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirDisciplina(@PathVariable String id) { disciplinaService.excluir(id); }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<UsuarioResponse> alunosDaDisciplina(@PathVariable String id) {
        return matriculaService.listarAlunosDaDisciplina(id, null);
    }

    // ----- professores -----
    @GetMapping("/professores")
    public List<UsuarioResponse> professores() { return usuarioService.listarProfessores(); }

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criarProfessor(@Valid @RequestBody ProfessorRequest req) {
        return usuarioService.criarProfessor(req);
    }

    @PutMapping("/professores/{id}")
    public UsuarioResponse atualizarProfessor(@PathVariable String id, @Valid @RequestBody ProfessorRequest req) {
        return usuarioService.atualizarProfessor(id, req);
    }

    @DeleteMapping("/professores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProfessor(@PathVariable String id) { usuarioService.excluirProfessor(id); }

    // ----- alunos -----
    @GetMapping("/alunos")
    public List<UsuarioResponse> alunos() { return usuarioService.listarAlunos(); }

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criarAluno(@Valid @RequestBody AlunoRequest req) { return usuarioService.criarAluno(req); }

    @PutMapping("/alunos/{id}")
    public UsuarioResponse atualizarAluno(@PathVariable String id, @Valid @RequestBody AlunoRequest req) {
        return usuarioService.atualizarAluno(id, req);
    }

    @DeleteMapping("/alunos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirAluno(@PathVariable String id) { usuarioService.excluirAluno(id); }

    // ----- currículos -----
    @GetMapping("/curriculos")
    public List<Curriculo> curriculos() { return curriculoService.listar(); }

    @PostMapping("/curriculos")
    public Curriculo gerarCurriculo(@Valid @RequestBody CurriculoRequest req) { return curriculoService.gerar(req); }

    // ----- períodos de matrícula -----
    @GetMapping("/periodos")
    public List<PeriodoMatricula> periodos() { return periodoService.listar(); }

    @PostMapping("/periodos")
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoMatricula abrirPeriodo(@Valid @RequestBody PeriodoRequest req) { return periodoService.abrir(req); }

    @PostMapping("/periodos/{id}/encerrar")
    public PeriodoMatricula encerrarPeriodo(@PathVariable String id) { return periodoService.encerrar(id); }

    // ----- cobranças -----
    @GetMapping("/cobrancas")
    public List<NotificacaoCobranca> cobrancas() { return cobrancaService.listar(); }
}
