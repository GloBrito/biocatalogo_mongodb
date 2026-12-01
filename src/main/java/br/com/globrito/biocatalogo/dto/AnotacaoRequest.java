package br.com.globrito.biocatalogo.dto;

/** Anotação recebida dentro do corpo de uma sequência. */
public record AnotacaoRequest(String nome, Integer inicio, Integer fim, String descricao) {
}
