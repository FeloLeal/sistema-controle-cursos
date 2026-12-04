package br.com.escola.cursos.service;

import br.com.escola.cursos.entity.Curso;
import br.com.escola.cursos.repository.CursoRepository;

import java.util.List;
import java.util.Optional;

public class CursoService {

    private final CursoRepository repository;

    public CursoService(CursoRepository repository) {
        this.repository = repository;
    }

    public Curso cadastrar(String nome, String descricao, int cargaHoraria) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do curso é obrigatório.");
        }
        if (nome.trim().length() > 120) {
            throw new IllegalArgumentException("O nome do curso deve ter no máximo 120 caracteres.");
        }
        if (descricao != null && descricao.length() > 500) {
            throw new IllegalArgumentException("A descrição deve ter no máximo 500 caracteres.");
        }
        if (cargaHoraria <= 0) {
            throw new IllegalArgumentException("A carga horária deve ser maior que zero.");
        }
        if (repository.existePorNome(nome.trim())) {
            throw new IllegalArgumentException("Já existe um curso com esse nome.");
        }

        return repository.salvar(new Curso(nome.trim(), descricao == null ? "" : descricao.trim(), cargaHoraria));
    }

    public List<Curso> listarTodos() {
        return repository.listarTodos();
    }

    public List<Curso> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe um nome ou trecho para a busca.");
        }
        return repository.buscarPorNome(nome.trim());
    }

    public Optional<Curso> buscarPorId(Long id) {
        return repository.buscarPorId(id);
    }
}
