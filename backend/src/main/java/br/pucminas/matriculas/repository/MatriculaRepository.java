package br.pucminas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdOrderByDataMatriculaDesc(String alunoId);

    List<Matricula> findByAlunoIdAndSemestreAndStatus(String alunoId, String semestre, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndSemestreAndStatus(String disciplinaId, String semestre, StatusMatricula status);

    List<Matricula> findBySemestre(String semestre);

    long countByAlunoIdAndSemestreAndTipoAndStatus(String alunoId, String semestre, TipoMatricula tipo,
                                                  StatusMatricula status);

    boolean existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus(String alunoId, String disciplinaId, String semestre,
                                                              StatusMatricula status);
}
