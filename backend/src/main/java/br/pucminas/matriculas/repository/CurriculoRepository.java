package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Curriculo;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {

    Optional<Curriculo> findBySemestreAndCursoId(String semestre, String cursoId);

    List<Curriculo> findBySemestre(String semestre);
}
