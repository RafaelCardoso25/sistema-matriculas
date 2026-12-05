package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusPeriodo;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {

    Optional<PeriodoMatricula> findFirstByStatusOrderByDataInicioDesc(StatusPeriodo status);

    List<PeriodoMatricula> findAllByOrderByDataInicioDesc();
}
