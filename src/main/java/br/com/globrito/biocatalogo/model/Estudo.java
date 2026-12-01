package br.com.globrito.biocatalogo.model;

import java.time.LocalDate;

/** Estudo de pesquisa que analisa sequências (relacionamento N..N). */
public class Estudo extends EntidadeBase {

    private final String titulo;
    private final String descricao;
    private final String pesquisadorResponsavel;
    private final LocalDate dataInicio;

    public Estudo(String titulo, String descricao, String pesquisadorResponsavel, LocalDate dataInicio) {
        this.titulo = Validador.textoObrigatorio(titulo, "titulo", 200);
        this.descricao = Validador.textoOpcional(descricao, "descricao", 1000);
        this.pesquisadorResponsavel =
                Validador.textoObrigatorio(pesquisadorResponsavel, "pesquisadorResponsavel", 150);
        this.dataInicio = Validador.obrigatorio(dataInicio, "dataInicio");
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getPesquisadorResponsavel() {
        return pesquisadorResponsavel;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }
}
