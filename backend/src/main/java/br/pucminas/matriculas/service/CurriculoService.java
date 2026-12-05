package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.CursoRepository;

/** A secretaria gera o currículo (disciplinas ofertadas) de cada curso para cada semestre. */
@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final CursoRepository cursoRepository;

    public CurriculoService(CurriculoRepository curriculoRepository, CursoRepository cursoRepository) {
        this.curriculoRepository = curriculoRepository;
        this.cursoRepository = cursoRepository;
    }

    public List<Curriculo> listar() {
        return curriculoRepository.findAll();
    }

    /** Cria ou substitui o currículo do curso no semestre. */
    public Curriculo gerar(CurriculoRequest req) {
        Curso curso = cursoRepository.findById(req.cursoId())
                .orElseThrow(() -> new RegraNegocioException("Curso inexistente."));
        List<String> invalidas = req.disciplinaIds().stream()
                .filter(id -> !curso.getDisciplinaIds().contains(id))
                .toList();
        if (!invalidas.isEmpty()) {
            throw new RegraNegocioException("Há disciplinas que não pertencem ao curso " + curso.getNome() + ".");
        }
        Curriculo curriculo = curriculoRepository.findBySemestreAndCursoId(req.semestre(), req.cursoId())
                .orElseGet(() -> new Curriculo(req.semestre(), req.cursoId(), List.of()));
        curriculo.setDisciplinaIds(req.disciplinaIds().stream().distinct().toList());
        return curriculoRepository.save(curriculo);
    }
}
