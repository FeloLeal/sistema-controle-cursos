package br.com.escola.cursos.repository;

import br.com.escola.cursos.config.JpaExecutor;
import br.com.escola.cursos.entity.Curso;

import java.util.List;
import java.util.Optional;

public class CursoRepository {

    public Curso salvar(Curso curso) {
        return JpaExecutor.executar(entityManager -> {
            entityManager.persist(curso);
            return curso;
        });
    }

    public List<Curso> listarTodos() {
        return JpaExecutor.executar(entityManager ->
                entityManager.createQuery("SELECT c FROM Curso c ORDER BY c.nome", Curso.class)
                        .getResultList()
        );
    }

    public Optional<Curso> buscarPorId(Long id) {
        return JpaExecutor.executar(entityManager ->
                Optional.ofNullable(entityManager.find(Curso.class, id))
        );
    }

    public List<Curso> buscarPorNome(String trecho) {
        return JpaExecutor.executar(entityManager -> entityManager
                .createQuery("SELECT c FROM Curso c WHERE LOWER(c.nome) LIKE LOWER(:nome) ORDER BY c.nome", Curso.class)
                .setParameter("nome", "%" + trecho.trim() + "%")
                .getResultList()
        );
    }

    public boolean existePorNome(String nome) {
        return JpaExecutor.executar(entityManager -> entityManager
                .createQuery("SELECT COUNT(c) FROM Curso c WHERE LOWER(c.nome) = LOWER(:nome)", Long.class)
                .setParameter("nome", nome.trim())
                .getSingleResult() > 0
        );
    }
}
