package br.com.globrito.biocatalogo.model;

/** Tipos de molécula aceitos e os símbolos válidos de cada um. */
public enum TipoSequencia {
    DNA("ACGT"),
    RNA("ACGU"),
    PROTEINA("ACDEFGHIKLMNPQRSTVWY");

    private final String alfabeto;

    TipoSequencia(String alfabeto) {
        this.alfabeto = alfabeto;
    }

    public String getAlfabeto() {
        return alfabeto;
    }

    public boolean aceita(char simbolo) {
        return alfabeto.indexOf(simbolo) >= 0;
    }
}
