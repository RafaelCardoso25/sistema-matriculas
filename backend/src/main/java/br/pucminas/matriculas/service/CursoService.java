package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.CursoRepository;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> listar() {
        return cursoRepository.findAll();
    }

    public Curso buscar(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado."));
    }

    public Curso criar(CursoRequest req) {
        return cursoRepository.save(new Curso(req.nome(), req.creditos()));
    }

    public Curso atualizar(String id, CursoRequest req) {
        Curso curso = buscar(id);
        curso.setNome(req.nome());
        curso.setCreditos(req.creditos());
        return cursoRepository.save(curso);
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (!curso.getDisciplinaIds().isEmpty()) {
            throw new RegraNegocioException("Curso possui disciplinas e não pode ser excluído.");
        }
        cursoRepository.delete(curso);
    }
}
