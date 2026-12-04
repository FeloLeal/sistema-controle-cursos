package br.com.escola.cursos.service;

import br.com.escola.cursos.entity.Aluno;
import br.com.escola.cursos.entity.Curso;
import br.com.escola.cursos.entity.Matricula;
import br.com.escola.cursos.report.RelatorioEngajamento;
import br.com.escola.cursos.repository.AlunoRepository;
import br.com.escola.cursos.repository.CursoRepository;
import br.com.escola.cursos.repository.MatriculaRepository;

import java.time.LocalDate;
import java.util.List;

public class MatriculaService {

    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;

    public MatriculaService(AlunoRepository alunoRepository,
                            CursoRepository cursoRepository,
                            MatriculaRepository matriculaRepository) {
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public Matricula matricular(String emailAluno, Long cursoId) {
        if (emailAluno == null || emailAluno.isBlank()) {
            throw new IllegalArgumentException("Informe o e-mail do aluno.");
        }
        if (cursoId == null || cursoId <= 0) {
            throw new IllegalArgumentException("Informe um ID de curso válido.");
        }

        Aluno aluno = alunoRepository.buscarPorEmail(emailAluno.trim())
                .orElseThrow(() -> new IllegalArgumentException("Aluno não encontrado com esse e-mail."));
        Curso curso = cursoRepository.buscarPorId(cursoId)
                .orElseThrow(() -> new IllegalArgumentException("Curso não encontrado com esse ID."));

        if (matriculaRepository.existePorAlunoECurso(aluno.getId(), curso.getId())) {
            throw new IllegalArgumentException("Esse aluno já está matriculado nesse curso.");
        }

        return matriculaRepository.salvar(new Matricula(aluno, curso, LocalDate.now()));
    }

    public List<Matricula> listarTodas() {
        return matriculaRepository.listarTodas();
    }

    public List<RelatorioEngajamento> gerarRelatorioEngajamento() {
        return matriculaRepository.gerarRelatorioEngajamento();
    }
}
