package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

/** Cadastro de alunos e professores pela secretaria. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, AlunoRepository alunoRepository,
                          ProfessorRepository professorRepository, CursoRepository cursoRepository,
                          DisciplinaRepository disciplinaRepository, MatriculaRepository matriculaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- alunos ----------

    public List<UsuarioResponse> listarAlunos() {
        return alunoRepository.listar().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse criarAluno(AlunoRequest req) {
        exigirSenha(req.senha());
        validarLoginLivre(req.login(), null);
        validarCurso(req.cursoId());
        Aluno aluno = new Aluno(req.nome(), req.login(), passwordEncoder.encode(req.senha()), req.email(),
                req.matricula(), req.cursoId());
        return UsuarioResponse.de(alunoRepository.save(aluno));
    }

    public UsuarioResponse atualizarAluno(String id, AlunoRequest req) {
        Aluno aluno = alunoRepository.buscar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
        validarLoginLivre(req.login(), id);
        validarCurso(req.cursoId());
        preencher(aluno, req.nome(), req.login(), req.senha(), req.email());
        aluno.setMatricula(req.matricula());
        aluno.setCursoId(req.cursoId());
        return UsuarioResponse.de(alunoRepository.save(aluno));
    }

    public void excluirAluno(String id) {
        Aluno aluno = alunoRepository.buscar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
        if (!matriculaRepository.findByAlunoIdOrderByDataMatriculaDesc(id).isEmpty()) {
            throw new RegraNegocioException("Aluno possui histórico de matrículas e não pode ser excluído.");
        }
        usuarioRepository.deleteById(aluno.getId());
    }

    // ---------- professores ----------

    public List<UsuarioResponse> listarProfessores() {
        return professorRepository.listar().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse criarProfessor(ProfessorRequest req) {
        exigirSenha(req.senha());
        validarLoginLivre(req.login(), null);
        Professor p = new Professor(req.nome(), req.login(), passwordEncoder.encode(req.senha()), req.email(),
                req.titulacao());
        return UsuarioResponse.de(professorRepository.save(p));
    }

    public UsuarioResponse atualizarProfessor(String id, ProfessorRequest req) {
        Professor p = professorRepository.buscar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado."));
        validarLoginLivre(req.login(), id);
        preencher(p, req.nome(), req.login(), req.senha(), req.email());
        p.setTitulacao(req.titulacao());
        return UsuarioResponse.de(professorRepository.save(p));
    }

    public void excluirProfessor(String id) {
        Professor p = professorRepository.buscar(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado."));
        if (!disciplinaRepository.findByProfessorIdOrderByNome(id).isEmpty()) {
            throw new RegraNegocioException("Professor está vinculado a disciplinas e não pode ser excluído.");
        }
        usuarioRepository.deleteById(p.getId());
    }

    // ---------- auxiliares ----------

    private void preencher(Usuario u, String nome, String login, String senha, String email) {
        u.setNome(nome);
        u.setLogin(login);
        u.setEmail(email);
        if (senha != null && !senha.isBlank()) {
            u.setSenha(passwordEncoder.encode(senha));
        }
    }

    private void exigirSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres.");
        }
    }

    private void validarLoginLivre(String login, String idAtual) {
        usuarioRepository.findByLogin(login)
                .filter(u -> !u.getId().equals(idAtual))
                .ifPresent(u -> {
                    throw new RegraNegocioException("Login já está em uso.");
                });
    }

    private void validarCurso(String cursoId) {
        if (!cursoRepository.existsById(cursoId)) {
            throw new RegraNegocioException("Curso inexistente.");
        }
    }
}
