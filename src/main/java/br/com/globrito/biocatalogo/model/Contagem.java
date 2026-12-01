package br.com.globrito.biocatalogo.model;

/** Resultado de um agrupamento: quantos registros existem para cada nome. */
public record Contagem(String nome, long total) {
}
