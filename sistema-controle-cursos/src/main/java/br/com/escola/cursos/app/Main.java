package br.com.escola.cursos.app;

import br.com.escola.cursos.config.JpaUtil;
import br.com.escola.cursos.entity.Aluno;
import br.com.escola.cursos.entity.Curso;
import br.com.escola.cursos.entity.Matricula;
import br.com.escola.cursos.report.RelatorioEngajamento;
import br.com.escola.cursos.repository.AlunoRepository;
import br.com.escola.cursos.repository.CursoRepository;
import br.com.escola.cursos.repository.MatriculaRepository;
import br.com.escola.cursos.service.AlunoService;
import br.com.escola.cursos.service.CursoService;
import br.com.escola.cursos.service.MatriculaService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private final Scanner scanner = new Scanner(System.in);
    private final AlunoService alunoService;
    private final CursoService cursoService;
    private final MatriculaService matriculaService;

    private Main() {
        AlunoRepository alunoRepository = new AlunoRepository();
        CursoRepository cursoRepository = new CursoRepository();
        MatriculaRepository matriculaRepository = new MatriculaRepository();

        alunoService = new AlunoService(alunoRepository);
        cursoService = new CursoService(cursoRepository);
        matriculaService = new MatriculaService(alunoRepository, cursoRepository, matriculaRepository);
    }

    public static void main(String[] args) {
        try {
            new Main().iniciar();
        } catch (RuntimeException erro) {
            System.err.println("Não foi possível iniciar o sistema: " + mensagemErro(erro));
        } finally {
            JpaUtil.encerrar();
        }
    }

    private void iniciar() {
        boolean executando = true;
        System.out.println("============================================");
        System.out.println("       SISTEMA DE CONTROLE DE CURSOS");
        System.out.println("============================================");

        while (executando) {
            exibirMenu();
            int opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarAluno();
                    case 2 -> listarAlunos();
                    case 3 -> buscarAlunoPorEmail();
                    case 4 -> cadastrarCurso();
                    case 5 -> listarCursos();
                    case 6 -> buscarCursoPorNome();
                    case 7 -> realizarMatricula();
                    case 8 -> listarMatriculas();
                    case 9 -> exibirRelatorioEngajamento();
                    case 0 -> {
                        executando = false;
                        System.out.println("Sistema encerrado.");
                    }
                    default -> System.out.println("Opção inválida. Escolha uma opção do menu.");
                }
            } catch (RuntimeException erro) {
                System.out.println("Não foi possível concluir a operação: " + mensagemErro(erro));
            }
        }
        scanner.close();
    }

    private void exibirMenu() {
        System.out.println("\n---------------- MENU ----------------");
        System.out.println("1  - Cadastrar aluno");
        System.out.println("2  - Listar alunos");
        System.out.println("3  - Buscar aluno por e-mail");
        System.out.println("4  - Cadastrar curso");
        System.out.println("5  - Listar cursos");
        System.out.println("6  - Buscar curso por nome");
        System.out.println("7  - Realizar matrícula");
        System.out.println("8  - Listar matrículas");
        System.out.println("9  - Relatório avançado de engajamento (bônus)");
        System.out.println("0  - Sair");
        System.out.println("--------------------------------------");
    }

    private void cadastrarAluno() {
        System.out.println("\n--- Cadastro de aluno ---");
        String nome = lerTexto("Nome: ");
        String email = lerTexto("E-mail: ");
        LocalDate nascimento = lerData("Data de nascimento (AAAA-MM-DD): ");
        Aluno aluno = alunoService.cadastrar(nome, email, nascimento);
        System.out.println("Aluno cadastrado com sucesso. ID: " + aluno.getId());
    }

    private void listarAlunos() {
        System.out.println("\n--- Alunos cadastrados ---");
        List<Aluno> alunos = alunoService.listarTodos();
        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
            return;
        }
        alunos.forEach(aluno -> System.out.printf(
                "ID: %d | Nome: %s | E-mail: %s | Nascimento: %s%n",
                aluno.getId(), aluno.getNome(), aluno.getEmail(), aluno.getDataNascimento()
        ));
    }

    private void buscarAlunoPorEmail() {
        String email = lerTexto("Informe o e-mail do aluno: ");
        alunoService.buscarPorEmail(email).ifPresentOrElse(
                aluno -> System.out.println(aluno),
                () -> System.out.println("Nenhum aluno encontrado com esse e-mail.")
        );
    }

    private void cadastrarCurso() {
        System.out.println("\n--- Cadastro de curso ---");
        String nome = lerTexto("Nome: ");
        String descricao = lerTexto("Descrição: ");
        int cargaHoraria = lerInteiro("Carga horária (em horas): ");
        Curso curso = cursoService.cadastrar(nome, descricao, cargaHoraria);
        System.out.println("Curso cadastrado com sucesso. ID: " + curso.getId());
    }

    private void listarCursos() {
        System.out.println("\n--- Cursos cadastrados ---");
        List<Curso> cursos = cursoService.listarTodos();
        if (cursos.isEmpty()) {
            System.out.println("Nenhum curso cadastrado.");
            return;
        }
        imprimirCursos(cursos);
    }

    private void buscarCursoPorNome() {
        String nome = lerTexto("Informe o nome ou parte do nome do curso: ");
        List<Curso> cursos = cursoService.buscarPorNome(nome);
        if (cursos.isEmpty()) {
            System.out.println("Nenhum curso encontrado.");
            return;
        }
        imprimirCursos(cursos);
    }

    private void realizarMatricula() {
        System.out.println("\n--- Nova matrícula ---");
        String email = lerTexto("E-mail do aluno: ");
        List<Curso> cursos = cursoService.listarTodos();
        if (cursos.isEmpty()) {
            System.out.println("Cadastre pelo menos um curso antes de matricular um aluno.");
            return;
        }
        System.out.println("Cursos disponíveis:");
        imprimirCursos(cursos);
        long cursoId = lerLong("ID do curso desejado: ");
        Matricula matricula = matriculaService.matricular(email, cursoId);
        System.out.printf("Matrícula realizada com sucesso. Número: %d | Data: %s%n",
                matricula.getId(), matricula.getDataMatricula());
    }

    private void listarMatriculas() {
        System.out.println("\n--- Matrículas realizadas ---");
        List<Matricula> matriculas = matriculaService.listarTodas();
        if (matriculas.isEmpty()) {
            System.out.println("Nenhuma matrícula encontrada.");
            return;
        }
        matriculas.forEach(matricula -> System.out.printf(
                "ID: %d | Aluno: %s (%s) | Curso: %s | Data: %s%n",
                matricula.getId(), matricula.getAluno().getNome(), matricula.getAluno().getEmail(),
                matricula.getCurso().getNome(), matricula.getDataMatricula()
        ));
    }

    private void exibirRelatorioEngajamento() {
        System.out.println("\n--- Relatório avançado de engajamento ---");
        List<RelatorioEngajamento> relatorio = matriculaService.gerarRelatorioEngajamento();
        if (relatorio.isEmpty()) {
            System.out.println("Nenhum curso cadastrado para apresentar no relatório.");
            return;
        }
        System.out.printf("%-6s | %-28s | %-16s | %-16s | %s%n",
                "ID", "CURSO", "ALUNOS", "MÉDIA DE IDADE", "MATRÍCULAS (30 DIAS)");
        System.out.println("-----------------------------------------------------------------------------------------");
        relatorio.forEach(item -> System.out.printf("%-6d | %-28s | %-16d | %-16.1f | %d%n",
                item.getCursoId(), limitar(item.getNomeCurso(), 28), item.getTotalAlunos(),
                item.getMediaIdade(), item.getMatriculasUltimos30Dias()));
        System.out.println("\nA média considera a idade atual dos alunos matriculados em cada curso.");
    }

    private void imprimirCursos(List<Curso> cursos) {
        cursos.forEach(curso -> System.out.printf(
                "ID: %d | Nome: %s | Carga horária: %d h | Descrição: %s%n",
                curso.getId(), curso.getNome(), curso.getCargaHoraria(), curso.getDescricao()
        ));
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private long lerLong(String mensagem) {
        while (true) {
            try {
                return Long.parseLong(lerTexto(mensagem));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um ID numérico válido.");
            }
        }
    }

    private LocalDate lerData(String mensagem) {
        while (true) {
            try {
                return LocalDate.parse(lerTexto(mensagem));
            } catch (DateTimeParseException erro) {
                System.out.println("Data inválida. Utilize o formato AAAA-MM-DD, por exemplo 2004-08-21.");
            }
        }
    }

    private static String limitar(String texto, int tamanho) {
        if (texto == null || texto.length() <= tamanho) {
            return texto == null ? "" : texto;
        }
        return texto.substring(0, tamanho - 3) + "...";
    }

    private static String mensagemErro(Throwable erro) {
        Throwable atual = erro;
        while (atual.getCause() != null && atual.getCause() != atual) {
            atual = atual.getCause();
        }
        String mensagem = atual.getMessage();
        return mensagem == null || mensagem.isBlank() ? erro.getClass().getSimpleName() : mensagem;
    }
}
