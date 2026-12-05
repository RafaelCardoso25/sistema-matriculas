package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;

/** Professores ficam na coleção "usuarios": toda consulta filtra por perfil. */
public interface ProfessorRepository extends MongoRepository<Professor, String> {

    List<Professor> findByPerfilOrderByNome(Perfil perfil);

    Optional<Professor> findByIdAndPerfil(String id, Perfil perfil);

    default List<Professor> listar() {
        return findByPerfilOrderByNome(Perfil.PROFESSOR);
    }

    default Optional<Professor> buscar(String id) {
        return findByIdAndPerfil(id, Perfil.PROFESSOR);
    }
}
