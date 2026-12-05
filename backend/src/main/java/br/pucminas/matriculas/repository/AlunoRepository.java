package br.pucminas.matriculas.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Perfil;

/** Alunos ficam na coleção "usuarios": toda consulta filtra por perfil. */
public interface AlunoRepository extends MongoRepository<Aluno, String> {

    List<Aluno> findByPerfilOrderByNome(Perfil perfil);

    Optional<Aluno> findByIdAndPerfil(String id, Perfil perfil);

    List<Aluno> findByIdInAndPerfilOrderByNome(Collection<String> ids, Perfil perfil);

    default List<Aluno> listar() {
        return findByPerfilOrderByNome(Perfil.ALUNO);
    }

    default Optional<Aluno> buscar(String id) {
        return findByIdAndPerfil(id, Perfil.ALUNO);
    }

    default List<Aluno> buscarTodos(Collection<String> ids) {
        return findByIdInAndPerfilOrderByNome(ids, Perfil.ALUNO);
    }
}
