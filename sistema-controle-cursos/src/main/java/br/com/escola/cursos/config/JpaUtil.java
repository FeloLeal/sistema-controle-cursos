package br.com.escola.cursos.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/** Centraliza a criação e o encerramento da conexão JPA. */
public final class JpaUtil {

    private static EntityManagerFactory factory;

    private JpaUtil() {
    }

    private static synchronized EntityManagerFactory getFactory() {
        if (factory == null || !factory.isOpen()) {
            Map<String, Object> propriedades = new HashMap<>();
            propriedades.put("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");
            propriedades.put("jakarta.persistence.jdbc.url", variavel("DB_URL", "jdbc:postgresql://localhost:5432/escola_cursos"));
            propriedades.put("jakarta.persistence.jdbc.user", variavel("DB_USER", "postgres"));
            propriedades.put("jakarta.persistence.jdbc.password", variavel("DB_PASSWORD", "postgres"));

            // O Hibernate cria e atualiza as tabelas conforme as entidades anotadas.
            propriedades.put("hibernate.hbm2ddl.auto", "update");
            propriedades.put("hibernate.show_sql", "false");
            propriedades.put("hibernate.format_sql", "true");
            propriedades.put("hibernate.jdbc.time_zone", "UTC");

            factory = Persistence.createEntityManagerFactory("escolaPU", propriedades);
        }
        return factory;
    }

    private static String variavel(String nome, String valorPadrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? valorPadrao : valor;
    }

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    public static synchronized void encerrar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
