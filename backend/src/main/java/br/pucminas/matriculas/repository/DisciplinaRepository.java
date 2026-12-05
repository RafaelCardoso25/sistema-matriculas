package br.pucminas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findByProfessorIdOrderByNome(String professorId);

    List<Disciplina> findByCursoIdOrderByNome(String cursoId);

    boolean existsByCodigo(String codigo);
}
