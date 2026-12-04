package br.com.escola.cursos.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.function.Function;

/** Executa operações JPA garantindo commit, rollback e fechamento do EntityManager. */
public final class JpaExecutor {

    private JpaExecutor() {
    }

    public static <T> T executar(Function<EntityManager, T> operacao) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        EntityTransaction transacao = entityManager.getTransaction();

        try {
            transacao.begin();
            T resultado = operacao.apply(entityManager);
            transacao.commit();
            return resultado;
        } catch (RuntimeException erro) {
            if (transacao.isActive()) {
                transacao.rollback();
            }
            throw erro;
        } finally {
            entityManager.close();
        }
    }
}
