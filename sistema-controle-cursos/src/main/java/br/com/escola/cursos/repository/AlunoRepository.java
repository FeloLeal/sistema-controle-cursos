package br.com.escola.cursos.repository;

import br.com.escola.cursos.config.JpaExecutor;
import br.com.escola.cursos.entity.Aluno;

import java.util.List;
import java.util.Optional;

public class AlunoRepository {

    public Aluno salvar(Aluno aluno) {
        return JpaExecutor.executar(entityManager -> {
            entityManager.persist(aluno);
            return aluno;
        });
    }

    public List<Aluno> listarTodos() {
        return JpaExecutor.executar(entityManager ->
                entityManager.createQuery("SELECT a FROM Aluno a ORDER BY a.nome", Aluno.class)
                        .getResultList()
        );
    }

    public Optional<Aluno> buscarPorEmail(String email) {
        return JpaExecutor.executar(entityManager -> entityManager
                .createQuery("SELECT a FROM Aluno a WHERE LOWER(a.email) = LOWER(:email)", Aluno.class)
                .setParameter("email", email.trim())
                .getResultStream()
                .findFirst()
        );
    }

    public boolean existePorEmail(String email) {
        return JpaExecutor.executar(entityManager -> entityManager
                .createQuery("SELECT COUNT(a) FROM Aluno a WHERE LOWER(a.email) = LOWER(:email)", Long.class)
                .setParameter("email", email.trim())
                .getSingleResult() > 0
        );
    }
}
