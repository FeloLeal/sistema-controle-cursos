package br.com.escola.cursos.service;

import br.com.escola.cursos.entity.Aluno;
import br.com.escola.cursos.repository.AlunoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public class AlunoService {

    private static final Pattern EMAIL_VALIDO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final AlunoRepository repository;

    public AlunoService(AlunoRepository repository) {
        this.repository = repository;
    }

    public Aluno cadastrar(String nome, String email, LocalDate dataNascimento) {
        validar(nome, email, dataNascimento);
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

        if (repository.existePorEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Já existe um aluno cadastrado com esse e-mail.");
        }

        return repository.salvar(new Aluno(nome.trim(), emailNormalizado, dataNascimento));
    }

    private void validar(String nome, String email, LocalDate dataNascimento) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do aluno é obrigatório.");
        }
        if (nome.trim().length() > 120) {
            throw new IllegalArgumentException("O nome deve ter no máximo 120 caracteres.");
        }
        if (email == null || !EMAIL_VALIDO.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        if (email.trim().length() > 160) {
            throw new IllegalArgumentException("O e-mail deve ter no máximo 160 caracteres.");
        }
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de nascimento deve ser válida e não pode estar no futuro.");
        }
    }

    public List<Aluno> listarTodos() {
        return repository.listarTodos();
    }

    public Optional<Aluno> buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Informe o e-mail para a busca.");
        }
        return repository.buscarPorEmail(email.trim());
    }
}
