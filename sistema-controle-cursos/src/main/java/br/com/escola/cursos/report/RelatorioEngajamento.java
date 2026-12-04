package br.com.escola.cursos.report;

/** Resultado do relatório avançado solicitado no desafio. */
public class RelatorioEngajamento {

    private final Long cursoId;
    private final String nomeCurso;
    private final long totalAlunos;
    private final double mediaIdade;
    private final long matriculasUltimos30Dias;

    public RelatorioEngajamento(Long cursoId, String nomeCurso, long totalAlunos,
                                double mediaIdade, long matriculasUltimos30Dias) {
        this.cursoId = cursoId;
        this.nomeCurso = nomeCurso;
        this.totalAlunos = totalAlunos;
        this.mediaIdade = mediaIdade;
        this.matriculasUltimos30Dias = matriculasUltimos30Dias;
    }

    public Long getCursoId() {
        return cursoId;
    }

    public String getNomeCurso() {
        return nomeCurso;
    }

    public long getTotalAlunos() {
        return totalAlunos;
    }

    public double getMediaIdade() {
        return mediaIdade;
    }

    public long getMatriculasUltimos30Dias() {
        return matriculasUltimos30Dias;
    }
}
