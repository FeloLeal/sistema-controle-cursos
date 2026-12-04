package br.com.escola.cursos.repository;

import br.com.escola.cursos.config.JpaExecutor;
import br.com.escola.cursos.entity.Aluno;
import br.com.escola.cursos.entity.Curso;
import br.com.escola.cursos.entity.Matricula;
import br.com.escola.cursos.report.RelatorioEngajamento;

import java.math.BigDecimal;
import java.util.List;

public class MatriculaRepository {

    public Matricula salvar(Matricula matricula) {
        return JpaExecutor.executar(entityManager -> {
            // Reassocia as referências usando o mesmo contexto de persistência da matrícula.
            Aluno alunoGerenciado = entityManager.getReference(Aluno.class, matricula.getAluno().getId());
            Curso cursoGerenciado = entityManager.getReference(Curso.class, matricula.getCurso().getId());
            matricula.setAluno(alunoGerenciado);
            matricula.setCurso(cursoGerenciado);
            entityManager.persist(matricula);
            return matricula;
        });
    }

    public boolean existePorAlunoECurso(Long alunoId, Long cursoId) {
        return JpaExecutor.executar(entityManager -> entityManager
                .createQuery("SELECT COUNT(m) FROM Matricula m WHERE m.aluno.id = :alunoId AND m.curso.id = :cursoId", Long.class)
                .setParameter("alunoId", alunoId)
                .setParameter("cursoId", cursoId)
                .getSingleResult() > 0
        );
    }

    public List<Matricula> listarTodas() {
        return JpaExecutor.executar(entityManager -> entityManager
                .createQuery("SELECT m FROM Matricula m JOIN FETCH m.aluno JOIN FETCH m.curso ORDER BY m.dataMatricula DESC, m.id DESC", Matricula.class)
                .getResultList()
        );
    }

    /** Consulta agregada específica do PostgreSQL para o bônus do desafio. */
    public List<RelatorioEngajamento> gerarRelatorioEngajamento() {
        String sql = """
                SELECT c.id,
                       c.nome,
                       COUNT(DISTINCT m.aluno_id) AS total_alunos,
                       COALESCE(ROUND(AVG(EXTRACT(YEAR FROM AGE(CURRENT_DATE, a.data_nascimento)))::numeric, 1), 0) AS media_idade,
                       COUNT(m.id) FILTER (
                           WHERE m.data_matricula BETWEEN CURRENT_DATE - INTERVAL '30 days' AND CURRENT_DATE
                       ) AS matriculas_ultimos_30_dias
                FROM cursos c
                LEFT JOIN matriculas m ON m.curso_id = c.id
                LEFT JOIN alunos a ON a.id = m.aluno_id
                GROUP BY c.id, c.nome
                ORDER BY c.nome
                """;

        return JpaExecutor.executar(entityManager -> {
            @SuppressWarnings("unchecked")
            List<Object[]> linhas = entityManager.createNativeQuery(sql).getResultList();

            return linhas.stream()
                    .map(linha -> new RelatorioEngajamento(
                            ((Number) linha[0]).longValue(),
                            (String) linha[1],
                            ((Number) linha[2]).longValue(),
                            ((Number) linha[3]).doubleValue(),
                            ((Number) linha[4]).longValue()
                    ))
                    .toList();
        });
    }
}
